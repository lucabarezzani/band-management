package lucabarezzani.bandmanagementbe.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;
import lucabarezzani.bandmanagementbe.services.PieceService;
import lucabarezzani.bandmanagementbe.utils.PieceFilters;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreatePiecePayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.PiecePayload;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;


@RestController 
@RequestMapping ("/api/pieces")
public class PieceController {

    private final PieceService pieceService;

    public PieceController (PieceService pieceService) {
        this.pieceService = pieceService;
    }

    @GetMapping
    @PreAuthorize("hasRole('DIRECTOR')")
    public Page<PiecePayload> getPieces(
        @Valid PieceFilters pieceFilters, 
        Pageable pageable) {
        return pieceService.search(pieceFilters, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTOR')")
    public PiecePayload getPiece(@PathVariable UUID id) {
        return pieceService.findById(id);
    }

    @PostMapping
    @PreAuthorize ("hasRole('DIRECTOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public PiecePayload createPiece(@RequestBody @Valid CreatePiecePayload payload) {
        return pieceService.save(payload);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTOR')")
    public PiecePayload updatePiece(@PathVariable UUID id,
        @RequestBody @Valid CreatePiecePayload payload) {
        return pieceService.updatePiece(id, payload);
    }

    @PutMapping(path = "/{id}/score", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('DIRECTOR')")
    public PiecePayload updateScore(@PathVariable UUID id,
        @RequestParam("file") MultipartFile file) {
            return pieceService.updateScore(id, file);
        }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePiece(@PathVariable UUID id) {
        pieceService.deletePiece(id);
    }

}
