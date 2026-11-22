package lucabarezzani.bandmanagementbe.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lucabarezzani.bandmanagementbe.entities.ConcertPiece;
import lucabarezzani.bandmanagementbe.entities.Part;
import lucabarezzani.bandmanagementbe.entities.PartAssignment;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.repositories.ConcertPieceRepository;
import lucabarezzani.bandmanagementbe.repositories.ConcertRepository;
import lucabarezzani.bandmanagementbe.repositories.PartAssignmentRepository;
import lucabarezzani.bandmanagementbe.repositories.PartRepository;
import lucabarezzani.bandmanagementbe.repositories.UserRepository;
import lucabarezzani.bandmanagementbe.utils.ConcertPieceId;
import lucabarezzani.bandmanagementbe.utils.PartAssignmentId;
import lucabarezzani.bandmanagementbe.utils.exceptions.BadRequestException;
import lucabarezzani.bandmanagementbe.utils.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdatePieceAssignmentsPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.AssignmentPayload;

@Service 
public class PartAssignmentService {

    private ConcertRepository concertRepository;
    private ConcertPieceRepository cpRepository;
    private PartAssignmentRepository paRepository;
    private PartRepository partRepository;
    private UserRepository userRepository;

    public PartAssignmentService (ConcertRepository concertRepository, 
            PartAssignmentRepository paRepository, 
            ConcertPieceRepository cpRepository, 
            PartRepository partRepository,
            UserRepository userRepository) {
        this.concertRepository = concertRepository;
        this.paRepository = paRepository;
        this.cpRepository = cpRepository;
        this.partRepository = partRepository;
        this.userRepository = userRepository;
    }

    private AssignmentPayload getAssignmentPayload(PartAssignment pa) {
        ConcertPiece cp = pa.getConcertPiece();
        Part part = pa.getPart();
        User user = pa.getUser();
        return new AssignmentPayload(
                user.getId(),
                user.getFirstName() + " " + user.getLastName(),
                cp.getPiece().getId(),
                cp.getPiece().getTitle(),
                cp.getPosition(),
                part.getId(),
                part.getInstrument().getName(),
                part.getVoice(),
                pa.getAuto(),
                part.getPdfUrl(),
                pa.getCreatedAt(),
                pa.getUpdatedAt());
    }


    public List<AssignmentPayload> getAssignments(UUID concertId, UUID pieceId) {
        if (!concertRepository.existsById(concertId))
            throw new NotFoundException("concert with id " + concertId + " is not found");

        if (pieceId == null)
            return paRepository.findGridByConcertId(concertId).stream()
                    .map(this::getAssignmentPayload)
                    .toList();
        else
            return paRepository.findGridByConcertIdAndPieceId(concertId, pieceId).stream()
                    .map(this::getAssignmentPayload)
                    .toList();
    }

    @Transactional
    public List<AssignmentPayload> generateAutoAssignments(UUID concertId) {
        if (!concertRepository.existsById(concertId))
            throw new NotFoundException("concert with id " + concertId + " is not found");

        // recupero la scaletta del concerto
        List<ConcertPiece> setlist = cpRepository.findByConcertIdOrderByPositionAsc(concertId);
        if (setlist.isEmpty()) {
            return List.of();
        }
        List<UUID> pieceIds = setlist.stream().map(cp -> cp.getId().getPieceId()).toList();

        // Recupero le parti per ogni pezzo:
        // id Pezzo -> id strumento -> parti in ordine di voce
        Map<UUID, Map<UUID, List<Part>>> partsByPieceAndInstrument = new HashMap<>();
        for (Part part : partRepository.findByPieceIdInOrderByVoiceAsc(pieceIds)) {
            partsByPieceAndInstrument
                    .computeIfAbsent(part.getPiece().getId(), k -> new HashMap<>())
                    .computeIfAbsent(part.getInstrument().getId(), k -> new ArrayList<>())
                    .add(part);
        }

        // Recupero i musicisti attivi
        // id Utente -> lista di musicisti in ordine di posto
        Map<UUID, List<User>> musiciansByInstrument = new HashMap<>();
        for (User user : userRepository.findByActiveTrueAndInstrumentIsNotNullOrderBySectionOrderAsc()) {
            musiciansByInstrument
                    .computeIfAbsent(user.getInstrument().getId(), k -> new ArrayList<>())
                    .add(user);
        }

        // Recupero chi ha già una parte assegnata
        Set<PartAssignmentId> alreadyAssigned = new HashSet<>();
        for (PartAssignment pa : paRepository.findByConcertPieceConcertId(concertId)) {
            alreadyAssigned.add(pa.getId());
        }

        // Distribuisco i musicisti tra le parti
        List<PartAssignment> toSave = new ArrayList<>();

        for (ConcertPiece cp : setlist) {
            Map<UUID, List<Part>> partsByInstrument =
                    partsByPieceAndInstrument.getOrDefault(cp.getId().getPieceId(), Map.of());

            for (Map.Entry<UUID, List<Part>> entry : partsByInstrument.entrySet()) {
                List<Part> parts = entry.getValue();
                List<User> musicians = musiciansByInstrument.getOrDefault(entry.getKey(), List.of());

                for (int i = 0; i < musicians.size(); i++) {
                    User musician = musicians.get(i);

                    // Se ha già una parte in questo pezzo (confermata o proposta), non la tocco
                    if (alreadyAssigned.contains(new PartAssignmentId(musician.getId(), cp.getId()))) {
                        continue;
                    }

                    // Divide i musicisti tra le parti il più equamente possibile, partendo dalla prima
                    Part part = parts.get(i * parts.size() / musicians.size());
                    toSave.add(new PartAssignment(musician, cp, part, true));
                }
            }
        }

        paRepository.saveAll(toSave);
        return getAssignments(concertId, null);
    }

    @Transactional
    public List<AssignmentPayload> updatePieceAssignments(UUID concertId, UUID pieceId,
                                                        UpdatePieceAssignmentsPayload payload) {
        ConcertPiece cp = cpRepository.findById(new ConcertPieceId(concertId, pieceId))
                .orElseThrow(() -> new NotFoundException(
                        "piece " + pieceId + " is not in the setlist of concert " + concertId));

        List<UpdatePieceAssignmentsPayload.AssignmentItem> items = payload.assignments();

        // Musicisti e parti richiesti, caricati con due query
        Map<UUID, User> usersById = userRepository
                .findAllById(items.stream().map(UpdatePieceAssignmentsPayload.AssignmentItem::userId).toList())
                .stream().collect(Collectors.toMap(User::getId, u -> u));
        Map<UUID, Part> partsById = partRepository
                .findAllById(items.stream().map(UpdatePieceAssignmentsPayload.AssignmentItem::partId).distinct().toList())
                .stream().collect(Collectors.toMap(Part::getId, p -> p));

        // Le assegnazioni attuali di questo pezzo, per musicista
        Map<UUID, PartAssignment> currentByUser = paRepository
                .findByConcertPieceConcertIdAndConcertPiecePieceId(concertId, pieceId).stream()
                .collect(Collectors.toMap(pa -> pa.getId().getUserId(), pa -> pa));

        Set<UUID> requestedUsers = new HashSet<>();
        List<PartAssignment> toSave = new ArrayList<>();

        for (UpdatePieceAssignmentsPayload.AssignmentItem item : items) {
            User user = usersById.get(item.userId());
            if (user == null || !user.isEnabled())
                throw new NotFoundException("active user " + item.userId() + " not found");

            Part part = partsById.get(item.partId());
            if (part == null)
                throw new NotFoundException("part " + item.partId() + " not found");
            if (!part.getPiece().getId().equals(pieceId))
                throw new BadRequestException("part " + part.getId() + " does not belong to this piece");

            if (user.getInstrument() == null || !user.getInstrument().getId().equals(part.getInstrument().getId()))
                throw new BadRequestException("part " + part.getId() + " is not for the instrument of user " + user.getId());

            requestedUsers.add(user.getId());
            PartAssignment current = currentByUser.get(user.getId());
            if (current != null) {
                current.reassign(part);
                toSave.add(current);
            } else
                toSave.add(new PartAssignment(user, cp, part, false));
        }

        // Chi non è nella lista non suona questo pezzo in questo concerto (perché nel PUT devono essere sempre passate tutte le assegnazioni)
        List<PartAssignment> removed = currentByUser.values().stream()
                .filter(pa -> !requestedUsers.contains(pa.getId().getUserId()))
                .toList();

        paRepository.deleteAll(removed);
        paRepository.saveAll(toSave);

        return getAssignments(concertId, pieceId);
    }

    @Transactional 
    public void confirmAssignments(UUID concertId) {
        if (!concertRepository.existsById(concertId))
            throw new NotFoundException("concert with id " + concertId + " is not found");

        List<PartAssignment> toConfirm = paRepository.findByConcertPieceConcertIdAndAutoTrue(concertId);
        toConfirm.forEach(PartAssignment::confirm);

        paRepository.saveAll(toConfirm);
    }

    public List<AssignmentPayload> getMyParts(UUID concertId, User user) {
        if (!concertRepository.existsById(concertId))
            throw new NotFoundException("concert with id " + concertId + " is not found");

        return paRepository.findMyParts(user.getId(), concertId).stream().map(this::getAssignmentPayload).toList();
    }
}
