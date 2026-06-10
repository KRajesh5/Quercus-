package com.fulfilment.application.monolith.warehouses.adapters;

import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class WarehouseReadService {

  @Inject
  WarehouseRepository warehouseRepository;

  @Transactional
  public Warehouse findByBusinessUnitCode(String code) {
    return warehouseRepository.findByBusinessUnitCode(code);
  }
}
