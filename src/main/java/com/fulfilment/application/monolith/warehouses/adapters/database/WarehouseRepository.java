package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import jakarta.persistence.TypedQuery;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  @Override
  public List<Warehouse> getAll() {
    return this.listAll().stream().map(DbWarehouse::toWarehouse).toList();
  }

  @Override
  public void create(Warehouse warehouse) {
    DbWarehouse dbWarehouse = new DbWarehouse();
    dbWarehouse.businessUnitCode = warehouse.businessUnitCode;
    dbWarehouse.location = warehouse.location;
    dbWarehouse.capacity = warehouse.capacity;
    dbWarehouse.stock = warehouse.stock;
    dbWarehouse.createdAt = warehouse.createdAt;
    dbWarehouse.archivedAt = warehouse.archivedAt;
    
    this.persist(dbWarehouse);
  }

  @Override
  public void update(Warehouse warehouse) {
    getEntityManager().createQuery(
      "UPDATE DbWarehouse w SET w.location = :loc, w.capacity = :cap, " +
      "w.stock = :stock, w.archivedAt = :archived WHERE w.businessUnitCode = :code")
      .setParameter("loc", warehouse.location)
      .setParameter("cap", warehouse.capacity)
      .setParameter("stock", warehouse.stock)
      .setParameter("archived", warehouse.archivedAt)
      .setParameter("code", warehouse.businessUnitCode)
      .executeUpdate();

    // Clear persistence context to see updates in subsequent queries
    getEntityManager().flush();
    getEntityManager().clear();
  }

  @Override
  public void remove(Warehouse warehouse) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'remove'");
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    DbWarehouse dbWarehouse = find("businessUnitCode", buCode).firstResult();
    return dbWarehouse != null ? dbWarehouse.toWarehouse() : null;
  }

  @Override
  public List<Warehouse> search(
      String codePrefix, String location, Integer minCapacity, Integer maxCapacity, boolean includeArchived) {
    StringBuilder jpql = new StringBuilder("SELECT w FROM DbWarehouse w WHERE 1=1");
    Map<String, Object> params = new HashMap<>();

    if (codePrefix != null && !codePrefix.isEmpty()) {
      jpql.append(" AND w.businessUnitCode LIKE :code");
      params.put("code", codePrefix + "%");
    }

    if (location != null && !location.isEmpty()) {
      jpql.append(" AND w.location = :location");
      params.put("location", location);
    }

    if (minCapacity != null) {
      jpql.append(" AND w.capacity >= :minCap");
      params.put("minCap", minCapacity);
    }

    if (maxCapacity != null) {
      jpql.append(" AND w.capacity <= :maxCap");
      params.put("maxCap", maxCapacity);
    }

    if (!includeArchived) {
      jpql.append(" AND w.archivedAt IS NULL");
    }

    TypedQuery<DbWarehouse> query = getEntityManager().createQuery(jpql.toString(), DbWarehouse.class);
    for (Map.Entry<String, Object> e : params.entrySet()) {
      query.setParameter(e.getKey(), e.getValue());
    }

    List<DbWarehouse> results = query.getResultList();
    return results.stream().map(DbWarehouse::toWarehouse).toList();
  }
}
