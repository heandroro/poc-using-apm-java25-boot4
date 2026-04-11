package br.com.suaempresa.grafica.application.inventory.usecase;

import br.com.suaempresa.grafica.domain.inventory.model.Material;
import br.com.suaempresa.grafica.domain.inventory.port.MaterialRepository;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class GetMaterialUseCase {

    private final MaterialRepository materialRepository;

    public GetMaterialUseCase(MaterialRepository materialRepository) {
        this.materialRepository = Objects.requireNonNull(materialRepository, "materialRepository must not be null");
    }

    public Material execute(UUID materialId) {
        Objects.requireNonNull(materialId, "materialId must not be null");
        return materialRepository.findById(materialId)
                .orElseThrow(() -> new NoSuchElementException("material not found"));
    }
}