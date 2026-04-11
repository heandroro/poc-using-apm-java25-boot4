package br.com.suaempresa.grafica.application.inventory.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.application.inventory.dto.CreateMaterialCommand;
import br.com.suaempresa.grafica.domain.inventory.model.Material;
import br.com.suaempresa.grafica.domain.inventory.port.MaterialRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateMaterialUseCaseTest {

  @Mock private MaterialRepository materialRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_create_material_when_sku_is_unique() {
    given(materialRepository.findBySku("SKU-1")).willReturn(Optional.empty());
    given(materialRepository.save(any(Material.class))).willAnswer(inv -> inv.getArgument(0));
    var command =
        new CreateMaterialCommand("SKU-1", "Papel", "kg", BigDecimal.ONE, new BigDecimal("5.00"));
    var useCase = new CreateMaterialUseCase(materialRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.sku()).isEqualTo("SKU-1");
  }

  @Test
  void should_throw_when_sku_already_exists() {
    var existing =
        Material.create(
            java.util.UUID.randomUUID(),
            "SKU-1",
            "Papel",
            "kg",
            BigDecimal.ONE,
            new BigDecimal("5.00"),
            java.time.OffsetDateTime.now());
    given(materialRepository.findBySku("SKU-1")).willReturn(Optional.of(existing));
    var command =
        new CreateMaterialCommand("SKU-1", "Papel", "kg", BigDecimal.ONE, new BigDecimal("5.00"));
    var useCase = new CreateMaterialUseCase(materialRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("material sku already exists");
  }

  @Test
  void should_create_material_without_lookup_when_sku_is_blank() {
    given(materialRepository.save(any(Material.class))).willAnswer(inv -> inv.getArgument(0));
    var command =
        new CreateMaterialCommand(" ", "Papel", "kg", BigDecimal.ONE, new BigDecimal("5.00"));
    var useCase = new CreateMaterialUseCase(materialRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.sku()).isNull();
  }
}
