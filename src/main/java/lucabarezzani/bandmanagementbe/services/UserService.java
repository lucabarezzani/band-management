package lucabarezzani.bandmanagementbe.services;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import lucabarezzani.bandmanagementbe.entities.Instrument;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.repositories.UserRepository;
import lucabarezzani.bandmanagementbe.utils.Constants;
import lucabarezzani.bandmanagementbe.utils.UserFilters;
import lucabarezzani.bandmanagementbe.utils.enums.ApplicationRoleEnum;
import lucabarezzani.bandmanagementbe.utils.exceptions.BadRequestException;
import lucabarezzani.bandmanagementbe.utils.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateUserPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.ReorderInstrumentMembersPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdateMyPasswordPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdateMyProfilePayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdatePasswordAdminPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdateUserInstrumentPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdateUserPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdateUserStatusPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.UserPayload;

@Service 
public class UserService {

    private final UserRepository userRepository;
    private final InstrumentService instrumentService;
    private final PasswordEncoder bcrypt;

    @Resource 
    private Cloudinary cloudinary;

    public UserService(UserRepository userRepository, InstrumentService instrumentService, PasswordEncoder bcrypt) {
        this.userRepository = userRepository;
        this.instrumentService = instrumentService;
        this.bcrypt = bcrypt;
    }

    private UserPayload getUserPayload(User u) {
        return new UserPayload(
            u.getId(),
            u.getUsername(),
            u.getEmail(),
            u.getFirstName(),
            u.getLastName(),
            u.getPhone(),
            u.getAvatarUrl(),
            u.getAvatarPublicId(),
            u.getRole(),
            u.getActive(),
            u.getInstrument() != null ? u.getInstrument().getId() : null,
            u.getSectionOrder(),
            u.getRegisteredAt(),
            u.getUpdatedAt()
        );
    }

    private static String toLikePattern(String q) {
        if (q == null || q.isBlank()) {
            return "%";
        }
        String escaped = q.trim().toLowerCase()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }

    @Transactional
    private void compactSection(UUID instrumentId) {
        List<User> members = userRepository.findByInstrumentIdAndActiveTrueOrderBySectionOrderAsc(instrumentId);

        // 1° passaggio: libera tutti i posti (i null non violano il vincolo UNIQUE)
        for (User u : members) {
            u.changeSectionOrder(null);
        }
        userRepository.saveAllAndFlush(members);

        // 2° passaggio: riassegna i posti da 1 in su, nello stesso ordine di prima
        for (int i = 0; i < members.size(); i++) {
            members.get(i).changeSectionOrder(i + 1);
        }
        userRepository.saveAll(members);
    }

    public Page<UserPayload> search(UserFilters uf, Pageable pageable) {
        String q = uf.q() == null ? "" : uf.q().trim().toLowerCase();

        return userRepository.search(uf.role(), uf.instrumentId(), uf.active(), toLikePattern(q), pageable).map(this::getUserPayload);
    }

    public UserPayload findById(UUID userId) {
        return getUserPayload(userRepository.findById(userId).orElseThrow(() -> new NotFoundException("user not found: " + userId)));
    }

    public UserPayload save(CreateUserPayload payload) {
        User toCreate = new User();
        toCreate.setUsername(payload.username());
        toCreate.setEmail(payload.email());
        toCreate.setPassword(bcrypt.encode(payload.password()));
        toCreate.setFirstName(payload.firstName());
        toCreate.setLastName(payload.lastName());
        toCreate.setPhone(payload.phone());
        if (payload.role() == null)
            toCreate.setRole(ApplicationRoleEnum.MUSICIAN);
        else
            toCreate.setRole(payload.role());
        toCreate.setActive(Boolean.TRUE);
        Instrument instrument = payload.instrumentId() != null
                ? instrumentService.findById(payload.instrumentId())
                : null;
        Integer order = instrument != null
                ? (userRepository.findMaxSectionOrder(instrument.getId()).orElse(0)) + 1
                : null;
        toCreate.assignInstrument(instrument, order);

        userRepository.save(toCreate);
        return getUserPayload(toCreate);
    }

    @Transactional 
    public UserPayload updateUserFull(UUID id, UpdateUserPayload payload) {
        User toUpdate = userRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("user not found: " + id));

        toUpdate.setEmail(payload.email());
        toUpdate.setFirstName(payload.firstName());
        toUpdate.setLastName(payload.lastName());
        toUpdate.setPhone(payload.phone());
        toUpdate.setRole(payload.role());

        Instrument oldInstrument = toUpdate.getInstrument();
        UUID oldId = oldInstrument != null ? oldInstrument.getId() : null;
        // Objects.equals() gestisce i null
        if (!Objects.equals(oldId, payload.instrumentId())) {
            Instrument instrument = payload.instrumentId() != null
                ? instrumentService.findById(payload.instrumentId())
                : null;
            Integer order = instrument != null
                    ? (userRepository.findMaxSectionOrder(instrument.getId()).orElse(0)) + 1
                    : null;
            toUpdate.assignInstrument(instrument, order);

            // la sezione vecchia deve essere ricompattata
            if (oldInstrument != null) compactSection(oldInstrument.getId());
        }

        User saved = userRepository.saveAndFlush(toUpdate);
        return getUserPayload(saved);
    }

    @Transactional 
    public UserPayload updateMyProfile(UUID id, UpdateMyProfilePayload payload) {
        User toUpdate = userRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("user not found: " + id));

        toUpdate.setEmail(payload.email());
        toUpdate.setFirstName(payload.firstName());
        toUpdate.setLastName(payload.lastName());
        toUpdate.setPhone(payload.phone());

        User saved = userRepository.saveAndFlush(toUpdate);
        return getUserPayload(saved);
    }

    @Transactional
    public UserPayload changeInstrument(UUID userId, UpdateUserInstrumentPayload payload) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
        Instrument target = instrumentService.findById(payload.instrumentId());
        UUID oldInstrumentId = user.getInstrument() != null ? user.getInstrument().getId() : null;

        List<User> section = new ArrayList<>(
                userRepository.findByInstrumentIdAndActiveTrueOrderBySectionOrderAsc(target.getId()));
        section.removeIf(u -> u.getId().equals(user.getId()));

        // Lo inserisco nella posizione richiesta; se è oltre la fine, va in fondo
        int index = Math.min(payload.sectionOrder(), section.size() + 1) - 1;
        section.add(index, user);

        // 1° passaggio: libero i posti
        for (User u : section) {
            u.assignInstrument(target, null);
        }
        userRepository.saveAllAndFlush(section);

        // 2° passaggio: riassegno da 1 in su
        for (int i = 0; i < section.size(); i++) {
            section.get(i).assignInstrument(target, i + 1);
        }
        userRepository.saveAllAndFlush(section);

        // Se ha cambiato strumento, la vecchia sezione si ricompatta
        if (oldInstrumentId != null && !oldInstrumentId.equals(target.getId())) {
            compactSection(oldInstrumentId);
        }

        return getUserPayload(user);
    }

    @Transactional
    public UserPayload changeStatus(UUID userId, UpdateUserStatusPayload payload) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
        
        if (payload.active() == user.isEnabled()) throw new RuntimeException("User's " + user.getId() + " status is already " + user.isEnabled());

        user.setActive(payload.active());

        if (!payload.active() && user.getInstrument() != null)
            user.changeSectionOrder(null);
        else {
            // questo perché se viene riattivato bisogna ripopolargli il sectionOrder
            if (user.getInstrument() != null)
                user.assignInstrument(user.getInstrument(), userRepository.findMaxSectionOrder(user.getInstrument().getId()).orElse(0) + 1);
        }
        userRepository.saveAndFlush(user);

        if (user.getInstrument() != null) compactSection(user.getInstrument().getId());

        return getUserPayload(user);
    }

    public List<UserPayload> getInstrumentMembers(UUID instrumentId) {
        // lo tengo per restituire 404 se lo strumento non esiste
        Instrument instrument = instrumentService.findById(instrumentId);

        List<User> members = userRepository.findByInstrumentIdAndActiveTrueOrderBySectionOrderAsc(instrumentId);

        return members.stream()
            .map(this::getUserPayload)
            .toList();
    }

    @Transactional 
    public List<UserPayload> updateInstrumentMembers(UUID instrumentId, ReorderInstrumentMembersPayload payload) {
        Instrument instrument = instrumentService.findById(instrumentId);

        List<User> members = userRepository.findByInstrumentIdAndActiveTrueOrderBySectionOrderAsc(instrumentId);
        Map<UUID, User> byId = members.stream()
            .collect(Collectors.toMap(User::getId, Function.identity()));

        List<UUID> memberIds = payload.userIds();
        if (memberIds.size() != byId.size() || !byId.keySet().equals(new HashSet<>(memberIds))) {
            throw new BadRequestException("The list must contain exactly the active members of this section");
        }

        // Gli utenti nell'ordine ricevuto dal maestro
        List<User> ordered = memberIds.stream()
            .map(byId::get)
            .toList();

        // 1° passaggio: libero i posti
        for (User u : ordered) {
            u.assignInstrument(instrument, null);
        }
        userRepository.saveAllAndFlush(ordered);

        // 2° passaggio: riassegno da 1 in su
        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).assignInstrument(instrument, i + 1);
        }
        userRepository.saveAllAndFlush(ordered);

        return ordered.stream()
            .map(this::getUserPayload)
            .toList();
    }

    @Transactional
    public UserPayload changeMyPassword(UUID id, UpdateMyPasswordPayload payload) {
        User toUpdate = userRepository.findById(id).orElseThrow(() -> new NotFoundException("user with id " + id + " is not found"));
        
        if (bcrypt.matches(payload.oldPassword(), toUpdate.getPassword())) {
            if (!bcrypt.matches(payload.newPassword(), toUpdate.getPassword())) {
                toUpdate.setPassword(bcrypt.encode(payload.newPassword()));

                User saved = userRepository.save(toUpdate);
                return getUserPayload(saved);
            } else throw new IllegalArgumentException("The old password should not be equal to the new one!");
        }

        throw new IllegalArgumentException("The old password is not right");
    }

    @Transactional
    public UserPayload changePassword(UUID id, UpdatePasswordAdminPayload payload) {
        User toUpdate = userRepository.findById(id).orElseThrow(() -> new NotFoundException("user with id " + id + " is not found"));

        if (!bcrypt.matches(payload.newPassword(), toUpdate.getPassword())) {
            toUpdate.setPassword(bcrypt.encode(payload.newPassword()));

            User saved = userRepository.save(toUpdate);
            return getUserPayload(saved);
        }
        
        throw new IllegalArgumentException("The old password should not be equal to the new one!");
    }

    @Transactional 
    public UserPayload changeMyAvatar (UUID id, MultipartFile file) {
        User found = userRepository.findById(id).orElseThrow(() -> new NotFoundException("user with id " + id + " is not found"));

        if (file.isEmpty()) {
            throw new BadRequestException("file is required");
        }

        String oldPublicId = found.getAvatarPublicId();

        try{
            if (Constants.ALLOWED_IMG_TYPES.contains(file.getContentType())) {
                Map uploaded = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap("folder", "band-management/avatars"));

                found.setAvatarPublicId((String) uploaded.get("public_id"));
                found.setAvatarUrl((String) uploaded.get("secure_url"));

                User saved = userRepository.saveAndFlush(found);
                
                if (oldPublicId != null) {
                    cloudinary.uploader().destroy(oldPublicId, ObjectUtils.emptyMap());
                }
                return getUserPayload(saved);
            }

            throw new BadRequestException("avatar must be a JPEG, PNG or WEBP image");

        } catch (IOException ex){
            ex.printStackTrace();
            throw new RuntimeException("error while uploading the avatar: " + ex.getMessage());
        }
    }

    @Transactional 
    public UserPayload deleteAvatar(UUID id) {
        User user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("user with id " + id + " not found"));

        try{
            if (user.getAvatarPublicId() != null) {
                cloudinary.uploader().destroy(user.getAvatarPublicId(), ObjectUtils.emptyMap());
            }

            user.setAvatarPublicId(null);
            user.setAvatarUrl(null);

            User saved = userRepository.saveAndFlush(user);

            return getUserPayload(saved);

        } catch (IOException ex){
            ex.printStackTrace();
            throw new RuntimeException("error while uploading the avatar: " + ex.getMessage());
        }
    }
}
