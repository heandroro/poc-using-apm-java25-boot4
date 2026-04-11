package br.com.suaempresa.grafica.application.inventory.usecase;

import br.com.suaempresa.grafica.domain.inventory.model.Material;
import br.com.suaempresa.grafica.domain.inventory.port.MaterialRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public final class ListMaterialsUseCase {

    private final MaterialRepository materialRepository;

    public ListMaterialsUseCase(MaterialRepository materialRepository) {
        this.materialRepository = Objects.requireNonNull(materialRepository, "materialRepository must not be null");
    }

    public List<Material> execute() {
        return materialRepository.findAll();
    }
}