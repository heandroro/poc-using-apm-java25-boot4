package br.com.suaempresa.grafica.application.inventory.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.inventory.model.Material;
import br.com.suaempresa.grafica.domain.inventory.port.MaterialRepository;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListMaterialsUseCaseTest {

  @Mock private MaterialRepository materialRepository;

  @Test
  void should_return_all_materials() {
    var material =
        Material.create(
            UUID.randomUUID(),
            "SKU-1",
            "Papel",
            "kg",
            BigDecimal.ONE,
            new BigDecimal("5.00"),
            OffsetDateTime.now());
    given(materialRepository.findAll()).willReturn(List.of(material));
    var useCase = new ListMaterialsUseCase(materialRepository);

    var result = useCase.execute();

    assertThat(result).hasSize(1);
  }

  @Test
  void should_return_empty_list_when_no_materials() {
    given(materialRepository.findAll()).willReturn(List.of());
    var useCase = new ListMaterialsUseCase(materialRepository);

    var result = useCase.execute();

    assertThat(result).isEmpty();
  }
}
