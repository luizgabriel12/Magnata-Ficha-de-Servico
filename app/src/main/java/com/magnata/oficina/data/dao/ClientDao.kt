package com.magnata.oficina.data.dao

import androidx.room.*
import com.magnata.oficina.data.entity.Client

@Dao
interface ClientDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(client: Client): Long

    @Update
    suspend fun update(client: Client)

    @Delete
    suspend fun delete(client: Client)

    @Query("SELECT * FROM clients WHERE id = :id")
    suspend fun getById(id: Long): Client?

    @Query("SELECT * FROM clients ORDER BY nome ASC")
    suspend fun getAll(): List<Client>

    // Busca por nome/telefone/placa com JOIN em vehicles para placa
    @Query(
        "SELECT DISTINCT c.* FROM clients c " +
                "LEFT JOIN vehicles v ON v.clientId = c.id " +
                "WHERE c.nome LIKE '%' || :query || '%' " +
                "OR c.telefone LIKE '%' || :query || '%' " +
                "OR (v.placa LIKE '%' || :query || '%') " +
                "ORDER BY c.nome ASC"
    )
    suspend fun searchClientsByNamePhonePlate(query: String): List<Client>
}

