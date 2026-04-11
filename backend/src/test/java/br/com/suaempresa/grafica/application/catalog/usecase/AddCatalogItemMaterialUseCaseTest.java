package br.com.suaempresa.grafica.application.catalog.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.application.catalog.dto.AddCatalogItemMaterialCommand;
import br.com.suaempresa.grafica.application.catalog.dto.CatalogItemMaterialView;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemMaterial;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemMaterialRepository;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import br.com.suaempresa.grafica.domain.inventory.model.Material;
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
class AddCatalogItemMaterialUseCaseTest {

  @Mock private CatalogItemRepository catalogItemRepository;
  @Mock private MaterialRepository materialRepository;
  @Mock private CatalogItemMaterialRepository catalogItemMaterialRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_add_material_to_catalog_item_when_valid() {
    var catalogItemId = UUID.randomUUID();
    var materialId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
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
    var material =
        Material.create(
            materialId, "MAT-1", "Papel", "kg", BigDecimal.ONE, new BigDecimal("5.00"), now);
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.of(catalogItem));
    given(materialRepository.findById(materialId)).willReturn(Optional.of(material));
    given(catalogItemMaterialRepository.findByCatalogItemIdAndMaterialId(catalogItemId, materialId))
        .willReturn(Optional.empty());
    given(catalogItemMaterialRepository.save(any(CatalogItemMaterial.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var command =
        new AddCatalogItemMaterialCommand(catalogItemId, materialId, new BigDecimal("0.25"));
    var useCase =
        new AddCatalogItemMaterialUseCase(
            catalogItemRepository, materialRepository, catalogItemMaterialRepository, FIXED_CLOCK);

    CatalogItemMaterialView result = useCase.execute(command);

    assertThat(result.catalogItemId()).isEqualTo(catalogItemId);
    assertThat(result.materialId()).isEqualTo(materialId);
  }

  @Test
  void should_throw_when_relation_already_exists() {
    var catalogItemId = UUID.randomUUID();
    var materialId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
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
    var material =
        Material.create(
            materialId, "MAT-1", "Papel", "kg", BigDecimal.ONE, new BigDecimal("5.00"), now);
    var relation =
        new CatalogItemMaterial(
            UUID.randomUUID(), catalogItemId, materialId, new BigDecimal("0.25"), now);
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.of(catalogItem));
    given(materialRepository.findById(materialId)).willReturn(Optional.of(material));
    given(catalogItemMaterialRepository.findByCatalogItemIdAndMaterialId(catalogItemId, materialId))
        .willReturn(Optional.of(relation));
    var command =
        new AddCatalogItemMaterialCommand(catalogItemId, materialId, new BigDecimal("0.25"));
    var useCase =
        new AddCatalogItemMaterialUseCase(
            catalogItemRepository, materialRepository, catalogItemMaterialRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("material already linked to catalog item");
  }

  @Test
  void should_throw_when_catalog_item_not_found() {
    var catalogItemId = UUID.randomUUID();
    var materialId = UUID.randomUUID();
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.empty());
    var command =
        new AddCatalogItemMaterialCommand(catalogItemId, materialId, new BigDecimal("0.25"));
    var useCase =
        new AddCatalogItemMaterialUseCase(
            catalogItemRepository, materialRepository, catalogItemMaterialRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("catalog item not found");
  }
}
