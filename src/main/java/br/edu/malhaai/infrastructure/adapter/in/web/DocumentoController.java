package br.edu.malhaai.infrastructure.adapter.in.web;

import br.edu.malhaai.application.port.in.IndexarDocumentosUseCase;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.IndexacaoResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/documentos")
public class DocumentoController {

    private final IndexarDocumentosUseCase indexarDocumentosUseCase;

    public DocumentoController(IndexarDocumentosUseCase indexarDocumentosUseCase) {
        this.indexarDocumentosUseCase = indexarDocumentosUseCase;
    }

    @PostMapping("/indexar")
    @PreAuthorize("hasAnyRole('PROFESSOR','COORDENACAO','DEV')")
    public IndexacaoResponse indexar() {
        return new IndexacaoResponse(indexarDocumentosUseCase.executar());
    }
}
