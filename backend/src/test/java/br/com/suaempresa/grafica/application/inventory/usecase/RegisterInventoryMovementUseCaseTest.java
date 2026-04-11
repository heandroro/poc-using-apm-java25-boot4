package br.com.suaempresa.grafica.application.inventory.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.application.inventory.dto.RegisterInventoryMovementCommand;
import br.com.suaempresa.grafica.domain.inventory.model.InventoryMovement;
import br.com.suaempresa.grafica.domain.inventory.model.InventoryMovementType;
import br.com.suaempresa.grafica.domain.inventory.model.Material;
import br.com.suaempresa.grafica.domain.inventory.port.InventoryMovementRepository;
import br.com.suaempresa.grafica.domain.inventory.port.MaterialRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegisterInventoryMovementUseCaseTest {

  @Mock private MaterialRepository materialRepository;
  @Mock private InventoryMovementRepository inventoryMovementRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_register_inventory_movement_when_material_found() {
    var materialId = UUID.randomUUID();
    var material =
        Material.create(
            materialId,
            "SKU-1",
            "Papel",
            "kg",
            BigDecimal.ONE,
            new BigDecimal("5.00"),
            OffsetDateTime.now(FIXED_CLOCK));
    given(materialRepository.findById(materialId)).willReturn(Optional.of(material));
    given(materialRepository.update(any(Material.class))).willAnswer(inv -> inv.getArgument(0));
    given(inventoryMovementRepository.save(any(InventoryMovement.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var command =
        new RegisterInventoryMovementCommand(
            materialId,
            InventoryMovementType.IN,
            new BigDecimal("10.00"),
            new BigDecimal("5.00"),
            null,
            null,
            null,
            "entrada");
    var useCase =
        new RegisterInventoryMovementUseCase(
            materialRepository, inventoryMovementRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.type()).isEqualTo(InventoryMovementType.IN);
    assertThat(result.quantity()).isEqualByComparingTo(new BigDecimal("10.00"));
  }

  @Test
  void should_throw_when_material_not_found() {
    var materialId = UUID.randomUUID();
    given(materialRepository.findById(materialId)).willReturn(Optional.empty());
    var command =
        new RegisterInventoryMovementCommand(
            materialId,
            InventoryMovementType.IN,
            new BigDecimal("10.00"),
            new BigDecimal("5.00"),
            null,
            null,
            null,
            "entrada");
    var useCase =
        new RegisterInventoryMovementUseCase(
            materialRepository, inventoryMovementRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("material not found");
  }
}
