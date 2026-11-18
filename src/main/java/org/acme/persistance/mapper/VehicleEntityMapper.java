package org.acme.persistance.mapper;

import org.acme.persistance.entity.VehicleEntity;
import org.codejargon.fluentjdbc.api.query.Mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class VehicleEntityMapper implements Mapper<VehicleEntity> {

    @Override
    public VehicleEntity map(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        String ownerFirstName = resultSet.getString("owner_first_name");
        String ownerLastName = resultSet.getString("owner_last_name");
        String licensePlate = resultSet.getString("license_plate");
        return new VehicleEntity(id, ownerFirstName, ownerLastName, licensePlate);
    }
}
