package com.fulfilment.application.monolith.warehouses.domain.ports;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import java.util.List;

public interface WarehouseStore {

  List<Warehouse> getAll();

  void create(Warehouse warehouse);

  void update(Warehouse warehouse);

  void remove(Warehouse warehouse);

  Warehouse findByBusinessUnitCode(String buCode);

  List<com.fulfilment.application.monolith.warehouses.domain.models.Warehouse> search(
      String codePrefix,
      String location,
      Integer minCapacity,
      Integer maxCapacity,
      boolean includeArchived);
}
