package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.warehouse.api.beans.Warehouse;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class WarehouseResourceImplTest {

  @Mock private com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository warehouseRepository;
  @Mock private com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation createWarehouseOperation;
  @Mock private com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation archiveWarehouseOperation;
  @Mock private com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation replaceWarehouseOperation;

  @InjectMocks private WarehouseResourceImpl resource;

  private com.fulfilment.application.monolith.warehouses.domain.models.Warehouse domainWarehouse;

  @BeforeEach
  public void setup() {
    domainWarehouse = new com.fulfilment.application.monolith.warehouses.domain.models.Warehouse();
    domainWarehouse.businessUnitCode = "BU-123";
    domainWarehouse.location = "LOC-1";
    domainWarehouse.capacity = 100;
    domainWarehouse.stock = 10;
  }

  @Test
  public void listAllWarehousesUnits_shouldReturnMappedList() {
    when(warehouseRepository.getAll()).thenReturn(java.util.List.of(domainWarehouse));

    var result = resource.listAllWarehousesUnits();

    assertNotNull(result);
    assertEquals(1, result.size());
    var r = result.get(0);
    assertEquals(domainWarehouse.businessUnitCode, r.getBusinessUnitCode());
    assertEquals(domainWarehouse.location, r.getLocation());
    assertEquals(domainWarehouse.capacity, r.getCapacity());
    assertEquals(domainWarehouse.stock, r.getStock());
  }

  @Test
  public void createANewWarehouseUnit_success() {
    Warehouse api = new Warehouse();
    api.setBusinessUnitCode("BU-123");
    api.setLocation("LOC-1");
    api.setCapacity(50);
    api.setStock(5);

    // create operation does not throw -> success
    doNothing().when(createWarehouseOperation).create(org.mockito.ArgumentMatchers.any());

    var created = resource.createANewWarehouseUnit(api);

    assertNotNull(created);
    assertEquals(api.getBusinessUnitCode(), created.getBusinessUnitCode());
    assertEquals(api.getLocation(), created.getLocation());
    assertEquals(api.getCapacity(), created.getCapacity());
    assertEquals(api.getStock(), created.getStock());
  }

  @Test
  public void createANewWarehouseUnit_validationError_shouldReturn400() {
    Warehouse api = new Warehouse();
    api.setBusinessUnitCode("BU-123");

    doThrow(new IllegalArgumentException("bad")).when(createWarehouseOperation).create(org.mockito.ArgumentMatchers.any());

    WebApplicationException ex = assertThrows(WebApplicationException.class, () -> resource.createANewWarehouseUnit(api));
    assertEquals(400, ex.getResponse().getStatus());
  }

  @Test
  public void getAWarehouseUnitByID_notFound_shouldReturn404() {
    when(warehouseRepository.findByBusinessUnitCode("missing")).thenReturn(null);

    WebApplicationException ex = assertThrows(WebApplicationException.class, () -> resource.getAWarehouseUnitByID("missing"));
    assertEquals(404, ex.getResponse().getStatus());
  }

  @Test
  public void getAWarehouseUnitByID_found_shouldReturnMapped() {
    when(warehouseRepository.findByBusinessUnitCode("BU-123")).thenReturn(domainWarehouse);

    var r = resource.getAWarehouseUnitByID("BU-123");

    assertNotNull(r);
    assertEquals(domainWarehouse.businessUnitCode, r.getBusinessUnitCode());
  }

  @Test
  public void archiveAWarehouseUnitByID_notFound_shouldReturn404() {
    when(warehouseRepository.findByBusinessUnitCode("missing")).thenReturn(null);

    WebApplicationException ex = assertThrows(WebApplicationException.class, () -> resource.archiveAWarehouseUnitByID("missing"));
    assertEquals(404, ex.getResponse().getStatus());
  }

  @Test
  public void archiveAWarehouseUnitByID_success() {
    when(warehouseRepository.findByBusinessUnitCode("BU-123")).thenReturn(domainWarehouse);
    doNothing().when(archiveWarehouseOperation).archive(domainWarehouse);

    resource.archiveAWarehouseUnitByID("BU-123");

    verify(archiveWarehouseOperation).archive(domainWarehouse);
  }

  @Test
  public void archiveAWarehouseUnitByID_validationError_shouldReturn400() {
    when(warehouseRepository.findByBusinessUnitCode("BU-123")).thenReturn(domainWarehouse);
    doThrow(new IllegalArgumentException("bad")).when(archiveWarehouseOperation).archive(domainWarehouse);

    WebApplicationException ex = assertThrows(WebApplicationException.class, () -> resource.archiveAWarehouseUnitByID("BU-123"));
    assertEquals(400, ex.getResponse().getStatus());
  }

  @Test
  public void replaceTheCurrentActiveWarehouse_success() {
    Warehouse api = new Warehouse();
    api.setLocation("NEW-LOC");
    api.setCapacity(200);
    api.setStock(20);

    var updatedDomain = new com.fulfilment.application.monolith.warehouses.domain.models.Warehouse();
    updatedDomain.businessUnitCode = "BU-123";
    updatedDomain.location = "NEW-LOC";
    updatedDomain.capacity = 200;
    updatedDomain.stock = 20;

    doNothing().when(replaceWarehouseOperation).replace(org.mockito.ArgumentMatchers.any());
    when(warehouseRepository.findByBusinessUnitCode("BU-123")).thenReturn(updatedDomain);

    var result = resource.replaceTheCurrentActiveWarehouse("BU-123", api);

    assertNotNull(result);
    assertEquals("BU-123", result.getBusinessUnitCode());
    assertEquals("NEW-LOC", result.getLocation());
  }

  @Test
  public void replaceTheCurrentActiveWarehouse_validationError_shouldReturn400() {
    Warehouse api = new Warehouse();
    api.setLocation("NEW-LOC");

    doThrow(new IllegalArgumentException("bad")).when(replaceWarehouseOperation).replace(org.mockito.ArgumentMatchers.any());

    WebApplicationException ex = assertThrows(WebApplicationException.class, () -> resource.replaceTheCurrentActiveWarehouse("BU-123", api));
    assertEquals(400, ex.getResponse().getStatus());
  }
}
