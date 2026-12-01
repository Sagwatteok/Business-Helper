package com.bizmate.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.bizmate.model.Store;
import com.bizmate.util.DbConnection;

public class StoreDao {
    public Store find() throws SQLException {
        String sql = "SELECT store_name, business_type FROM store_settings WHERE id = 1";

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                return new Store(result.getString("store_name"), result.getString("business_type"));
            }
        }
        return null;
    }

    public void save(Store store) throws SQLException {
        String sql = "MERGE INTO store_settings (id, store_name, business_type) KEY(id) VALUES (1, ?, ?)";

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, store.getName());
            statement.setString(2, store.getBusinessType());
            statement.executeUpdate();
        }
    }
}
