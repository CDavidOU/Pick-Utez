package mx.edu.utez.pickutez.data.repository

import kotlinx.coroutines.flow.Flow
import mx.edu.utez.pickutez.data.local.Roles
import mx.edu.utez.pickutez.data.local.UserPreferencesRepository
import mx.edu.utez.pickutez.data.local.UserSession
import mx.edu.utez.pickutez.data.local.dao.UserDao
import mx.edu.utez.pickutez.data.local.entity.UserEntity
import mx.edu.utez.pickutez.data.remote.ApiService
import mx.edu.utez.pickutez.data.remote.dto.LoginRequest
import mx.edu.utez.pickutez.data.remote.dto.RegisterRequest
import mx.edu.utez.pickutez.data.remote.dto.UpdateUserRequest
import java.security.MessageDigest
import java.time.Instant

class AuthRepository(
    private val apiService: ApiService,
    private val userDao: UserDao,
    private val preferencesRepository: UserPreferencesRepository
) {
    val sessionFlow: Flow<UserSession> = preferencesRepository.userSessionFlow

    suspend fun login(matricula: String, password: String): Result<UserSession> {
        val cleanMatricula = matricula.trim()
        return try {
            val response = apiService.login(LoginRequest(cleanMatricula, password))
            if (response.isSuccessful && response.body()?.success == true && response.body()?.user != null) {
                val user = response.body()!!.user!!
                val rol = user.rol ?: Roles.CLIENTE
                userDao.insertUser(
                    UserEntity(
                        matricula = user.matricula,
                        nombres = user.nombres,
                        apellidos = user.apellidos,
                        passwordHash = hashPassword(password),
                        rol = rol,
                        correo = user.correo ?: "",
                        telefono = user.telefono ?: "",
                        createdAt = user.createdAt ?: Instant.now().toString()
                    )
                )
                preferencesRepository.saveSession(user.matricula, user.nombres, user.apellidos, rol)
                Result.success(UserSession(user.matricula, user.nombres, user.apellidos, rol, true))
            } else {
                Result.failure(Exception(response.body()?.message ?: "Credenciales inválidas"))
            }
        } catch (e: Exception) {
            // Respaldo Offline: validar contra caché local en Room
            val localUser = userDao.getUserByMatricula(cleanMatricula)
            if (localUser != null && localUser.passwordHash == hashPassword(password)) {
                preferencesRepository.saveSession(
                    localUser.matricula, localUser.nombres, localUser.apellidos, localUser.rol
                )
                Result.success(
                    UserSession(localUser.matricula, localUser.nombres, localUser.apellidos, localUser.rol, true)
                )
            } else {
                Result.failure(Exception("Sin conexión o usuario no registrado localmente"))
            }
        }
    }

    suspend fun register(
        matricula: String,
        nombres: String,
        apellidos: String,
        password: String,
        rol: String
    ): Result<UserSession> {
        val cleanMatricula = matricula.trim()
        val now = Instant.now().toString()
        val passwordHash = hashPassword(password)

        return try {
            val response = apiService.register(
                RegisterRequest(cleanMatricula, nombres.trim(), apellidos.trim(), password, rol)
            )
            if (response.isSuccessful && response.body()?.success == true) {
                userDao.insertUser(
                    UserEntity(
                        matricula = cleanMatricula,
                        nombres = nombres.trim(),
                        apellidos = apellidos.trim(),
                        passwordHash = passwordHash,
                        rol = rol,
                        createdAt = now
                    )
                )
                preferencesRepository.saveSession(cleanMatricula, nombres.trim(), apellidos.trim(), rol)
                Result.success(UserSession(cleanMatricula, nombres.trim(), apellidos.trim(), rol, true))
            } else {
                val errorMsg = when (response.code()) {
                    409 -> "La matrícula ya existe"
                    404 -> "Ruta no encontrada en Oracle (404)"
                    401, 403 -> "Acceso denegado en Oracle (${response.code()})"
                    else -> "Error del servidor (${response.code()})"
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            // Registro local si no hay servidor disponible
            if (userDao.getUserByMatricula(cleanMatricula) != null) {
                return Result.failure(Exception("La matrícula ya está registrada localmente"))
            }
            userDao.insertUser(
                UserEntity(
                    matricula = cleanMatricula,
                    nombres = nombres.trim(),
                    apellidos = apellidos.trim(),
                    passwordHash = passwordHash,
                    rol = rol,
                    createdAt = now
                )
            )
            preferencesRepository.saveSession(cleanMatricula, nombres.trim(), apellidos.trim(), rol)
            Result.success(UserSession(cleanMatricula, nombres.trim(), apellidos.trim(), rol, true))
        }
    }

    suspend fun getUser(matricula: String): UserEntity? = userDao.getUserByMatricula(matricula)

    /** UPDATE del usuario: actualiza Room, la sesión y (si hay red) la nube. */
    suspend fun updateProfile(
        matricula: String,
        nombres: String,
        apellidos: String,
        correo: String,
        telefono: String
    ): Result<Unit> {
        val local = userDao.getUserByMatricula(matricula)
            ?: return Result.failure(Exception("Usuario no encontrado"))

        userDao.insertUser(
            local.copy(
                nombres = nombres,
                apellidos = apellidos,
                correo = correo,
                telefono = telefono
            )
        )
        preferencesRepository.saveSession(matricula, nombres, apellidos, local.rol)

        try {
            apiService.updateUser(matricula, UpdateUserRequest(nombres, apellidos, correo, telefono))
        } catch (_: Exception) {
            // Permanece guardado localmente
        }
        return Result.success(Unit)
    }

    suspend fun logout() {
        preferencesRepository.clearSession()
    }

    private fun hashPassword(raw: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
