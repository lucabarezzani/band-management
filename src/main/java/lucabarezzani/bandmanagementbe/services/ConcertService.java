package lucabarezzani.bandmanagementbe.services;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.openpdf.text.Document;
import org.openpdf.text.Font;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lucabarezzani.bandmanagementbe.entities.Concert;
import lucabarezzani.bandmanagementbe.entities.ConcertPiece;
import lucabarezzani.bandmanagementbe.entities.Piece;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.repositories.ConcertPieceRepository;
import lucabarezzani.bandmanagementbe.repositories.ConcertRepository;
import lucabarezzani.bandmanagementbe.repositories.PieceRepository;
import lucabarezzani.bandmanagementbe.utils.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateConcertPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdateSetlistPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdateSiaeStatusPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.EventPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.SetlistPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.SetlistPayload.SetlistItemPayload;

@Service 
public class ConcertService {
    private ConcertRepository concertRepository;
    private ConcertPieceRepository concertPieceRepository;
    private PieceRepository pieceRepository;
    private EventService eventService;
    private PieceService pieceService;

    public ConcertService (ConcertRepository concertRepository, ConcertPieceRepository concertPieceRepository, PieceRepository pieceRepository, EventService eventService, PieceService pieceService) {
        this.concertRepository = concertRepository;
        this.concertPieceRepository = concertPieceRepository;
        this.eventService = eventService;
        this.pieceService = pieceService;
        this.pieceRepository = pieceRepository;
    }

    private String formatDuration(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);   // es. 4:05
    }

    public EventPayload save(CreateConcertPayload payload, User currentUser) {
        Concert tocreate = new Concert();
        eventService.applyCommonFields(tocreate, payload);
        tocreate.setSiaeStatus(payload.siaeStatus());
        tocreate.setUniform(payload.uniform());
        tocreate.setCreatedBy(currentUser);

        concertRepository.save(tocreate);
        return eventService.getEventPayload(tocreate);
    }

    @Transactional 
    public EventPayload update(UUID concertId, CreateConcertPayload payload) {
        Concert found = concertRepository.findById(concertId).orElseThrow(() -> new NotFoundException("concert with id " + concertId +  " is not found"));

        eventService.applyCommonFields(found,payload);
        found.setSiaeStatus(payload.siaeStatus());
        found.setUniform(payload.uniform());

        Concert updated = concertRepository.saveAndFlush(found);
        return eventService.getEventPayload(updated);
    }

    public SetlistPayload getSetlist(UUID concertId) {
        Concert found = concertRepository.findById(concertId).orElseThrow(() -> new NotFoundException("concert with id " + concertId +  " is not found"));

        List<ConcertPiece> setlist = concertPieceRepository.findByConcertIdOrderByPositionAsc(concertId);

        List<SetlistPayload.SetlistItemPayload> items = setlist.stream()
            .map(cp -> new SetlistPayload.SetlistItemPayload(
                cp.getPosition(),
                pieceService.getPiecePayload(cp.getPiece())
            )).toList();

        int totalSeconds = setlist.stream()
            .map(cp -> cp.getPiece().getDuration())
            .mapToInt(Integer::intValue)
            .sum();

        return new SetlistPayload(found.getId(), found.getTitle(), totalSeconds, items);
    }

    @Transactional
    public SetlistPayload updateSetlist(UUID concertId, UpdateSetlistPayload payload) {
        Concert found = concertRepository.findById(concertId).orElseThrow(() -> new NotFoundException("concert with id " + concertId +  " is not found"));

        List<ConcertPiece> setlist = concertPieceRepository.findByConcertIdOrderByPositionAsc(concertId);
        List<UUID> idsFromPayload = payload.pieceIds();

        Map<UUID, Piece> piecesById = new HashMap<>();
        for (Piece p : pieceRepository.findAllById(idsFromPayload))
            piecesById.put(p.getId(), p);
        if (piecesById.size() != idsFromPayload.size()) {
            List<UUID> missing = idsFromPayload.stream()
                    .filter(id -> !piecesById.containsKey(id))
                    .toList();
            throw new NotFoundException("pieces not found: " + missing);
        }

        Map<UUID,ConcertPiece> currentByPieceId = new HashMap<>();
        for (ConcertPiece cp : setlist)
            currentByPieceId.put(cp.getPiece().getId(), cp);

        Set<UUID> newIdSet = new HashSet<>(idsFromPayload);

        // rimuovo i pezzi che non ci sono più nel payload
        List<ConcertPiece> removed = currentByPieceId.values().stream()
            .filter(cp -> !newIdSet.contains(cp.getId().getPieceId()))
            .toList();
        concertPieceRepository.deleteAll(removed);

        // metto numeri negativi per i pezzi che restano, per rispettare il not null nell'entità
        List<ConcertPiece> kept = currentByPieceId.values().stream()
            .filter(cp -> newIdSet.contains(cp.getId().getPieceId()))
            .toList();
        int temporaryPosition = -1;
        for (ConcertPiece cp : kept) {
            cp.setPosition(temporaryPosition--);
        }
        concertPieceRepository.saveAllAndFlush(kept);

        // riordino i pezzi con l'ordine nuovo scelto dall'utente
        List<ConcertPiece> toSave = new ArrayList<>();
        for (int i = 0; i < idsFromPayload.size(); i++) {
            UUID pieceId = idsFromPayload.get(i);
            int position = i + 1;

            ConcertPiece existing = currentByPieceId.get(pieceId);
            if (existing != null) {
                existing.setPosition(position);
                toSave.add(existing);
            } else {
                toSave.add(new ConcertPiece(found, piecesById.get(pieceId), position));
            }
        }
        concertPieceRepository.saveAllAndFlush(toSave);

        return getSetlist(concertId);
    }

    @Transactional 
    public EventPayload updateSiaeStatus(UUID concertId, UpdateSiaeStatusPayload payload) {
        Concert found = concertRepository.findById(concertId).orElseThrow(() -> new NotFoundException("concert with id " + concertId +  " is not found"));

        found.setSiaeStatus(payload.newStatus());
        concertRepository.saveAndFlush(found);

        return eventService.getEventPayload(found);
    }

    public byte[] generateSetlistPdf(UUID concertId) {
        SetlistPayload setlist = getSetlist(concertId);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, out);
        document.open();

        document.add(new Paragraph(setlist.concertTitle(), new Font(Font.HELVETICA, 18, Font.BOLD)));
        document.add(new Paragraph(" "));

        // Tabella a 4 colonne, con larghezze relative
        PdfPTable table = new PdfPTable(new float[]{1, 6, 4, 2});
        table.setWidthPercentage(100);
        table.addCell("#");
        table.addCell("Title");
        table.addCell("Composer");
        table.addCell("Duration");

        for (SetlistItemPayload item : setlist.pieces()) {
            table.addCell(String.valueOf(item.position()));
            table.addCell(item.piece().title());
            table.addCell(item.piece().composer());
            table.addCell(formatDuration(item.piece().duration()));
        }
        document.add(table);

        document.add(new Paragraph("Total duration: " + formatDuration(setlist.totalDurationSeconds())));
        document.close();

        return out.toByteArray();
    }

}
