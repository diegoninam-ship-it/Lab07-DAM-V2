package com.gymtracker.data.dao

import androidx.room.*
import com.gymtracker.data.model.Usuario

@Dao
interface UsuarioDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(usuario: Usuario)

    @Query("SELECT * FROM Usuario WHERE nombre_usuario = :user AND password = :pass LIMIT 1")
    suspend fun buscarPorCredenciales(user: String, pass: String): Usuario?

    @Query("SELECT * FROM Usuario WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): Usuario?

    @Query("SELECT * FROM Usuario WHERE nombre_usuario = :nombreUsuario LIMIT 1")
    suspend fun buscarPorNombreUsuario(nombreUsuario: String): Usuario?

    @Query("SELECT COUNT(*) FROM Rutina WHERE usuario_id = :id")
    suspend fun contarRutinas(id: Int): Int

    @Query("SELECT COALESCE(SUM(peso_kg * series * repeticiones), 0.0) FROM Rutina WHERE usuario_id = :id")
    suspend fun sumaVolumenTotal(id: Int): Double
}