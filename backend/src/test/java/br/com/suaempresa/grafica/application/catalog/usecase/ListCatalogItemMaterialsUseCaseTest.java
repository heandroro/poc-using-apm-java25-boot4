package br.com.suaempresa.grafica.application.catalog.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemMaterial;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemMaterialRepository;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import br.com.suaempresa.grafica.domain.inventory.model.Material;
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
class ListCatalogItemMaterialsUseCaseTest {

  @Mock private CatalogItemRepository catalogItemRepository;
  @Mock private CatalogItemMaterialRepository catalogItemMaterialRepository;
  @Mock private MaterialRepository materialRepository;

  @Test
  void should_list_materials_for_catalog_item() {
    var catalogItemId = UUID.randomUUID();
    var materialId = UUID.randomUUID();
    var now = OffsetDateTime.now();
    var catalogItem =
        CatalogItem.create(
            catalogItemId,
            CatalogItemType.PRODUCT,
            "SKU-1",
            "Banner",
            "Desc",
            "un",
            new BigDecimal("10.00"),
            2,
            now);
    var relation =
        new CatalogItemMaterial(
            UUID.randomUUID(), catalogItemId, materialId, new BigDecimal("0.25"), now);
    var material =
        Material.create(
            materialId, "MAT-1", "Papel", "kg", BigDecimal.ONE, new BigDecimal("5.00"), now);
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.of(catalogItem));
    given(catalogItemMaterialRepository.findByCatalogItemId(catalogItemId))
        .willReturn(List.of(relation));
    given(materialRepository.findById(materialId)).willReturn(Optional.of(material));
    var useCase =
        new ListCatalogItemMaterialsUseCase(
            catalogItemRepository, catalogItemMaterialRepository, materialRepository);

    var result = useCase.execute(catalogItemId);

    assertThat(result).hasSize(1);
    assertThat(result.getFirst().materialId()).isEqualTo(materialId);
  }

  @Test
  void should_throw_when_catalog_item_not_found() {
    var catalogItemId = UUID.randomUUID();
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.empty());
    var useCase =
        new ListCatalogItemMaterialsUseCase(
            catalogItemRepository, catalogItemMaterialRepository, materialRepository);

    assertThatThrownBy(() -> useCase.execute(catalogItemId))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("catalog item not found");
  }
}
