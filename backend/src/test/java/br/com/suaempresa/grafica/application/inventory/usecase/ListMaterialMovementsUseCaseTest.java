package br.com.suaempresa.grafica.application.inventory.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.inventory.model.InventoryMovement;
import br.com.suaempresa.grafica.domain.inventory.model.InventoryMovementType;
import br.com.suaempresa.grafica.domain.inventory.model.Material;
import br.com.suaempresa.grafica.domain.inventory.port.InventoryMovementRepository;
import br.com.suaempresa.grafica.domain.inventory.port.MaterialRepository;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListMaterialMovementsUseCaseTest {

  @Mock private MaterialRepository materialRepository;
  @Mock private InventoryMovementRepository inventoryMovementRepository;

  @Test
  void should_return_material_movements_when_material_exists() {
    var materialId = UUID.randomUUID();
    var material =
        Material.create(
            materialId,
            "SKU-1",
            "Papel",
            "kg",
            BigDecimal.ONE,
            new BigDecimal("5.00"),
            OffsetDateTime.now());
    var movement =
        new InventoryMovement(
            UUID.randomUUID(),
            materialId,
            InventoryMovementType.IN,
            new BigDecimal("10.00"),
            new BigDecimal("5.00"),
            null,
            null,
            OffsetDateTime.now(),
            "notes",
            OffsetDateTime.now());
    given(materialRepository.findById(materialId)).willReturn(Optional.of(material));
    given(inventoryMovementRepository.findByMaterialId(materialId)).willReturn(List.of(movement));
    var useCase = new ListMaterialMovementsUseCase(materialRepository, inventoryMovementRepository);

    var result = useCase.execute(materialId);

    assertThat(result).hasSize(1);
  }

  @Test
  void should_throw_when_material_not_found() {
    var materialId = UUID.randomUUID();
    given(materialRepository.findById(materialId)).willReturn(Optional.empty());
    var useCase = new ListMaterialMovementsUseCase(materialRepository, inventoryMovementRepository);

    assertThatThrownBy(() -> useCase.execute(materialId))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("material not found");
  }
}
