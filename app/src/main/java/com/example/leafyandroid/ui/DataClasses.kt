package com.example.leafyandroid.ui

// 1. IMPORT QUE ESTAVA FALTANDO
import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName
import java.util.UUID

// =========================================================================
// 2. DEFINIÇÃO DAS CLASSES DE DADOS
// =========================================================================

/**
 * Representa o perfil de um usuário no Firestore.
 */
data class UserProfile(
    val id: String = "",
    val name: String = "",
    val role: String = UserRole.ESTUDANTE.roleName, // Armazena como String no Firestore
    val profileImageURL: String? = null
)

/**
 * Representa uma mensagem no chat.
 * O 'var' é usado para que o ViewModel possa modificar 'isCurrentUser' e 'id' após
 * o objeto ser criado a partir dos dados do Firestore.
 *
 * @property text O conteúdo da mensagem.
 * @property userName O nome de quem enviou.
 * @property userID O ID de quem enviou.
 * @property timestamp A data/hora que foi enviada.
 * @property isCurrentUser (Local) Verdadeiro se a mensagem foi enviada pelo usuário logado.
 * @property id (Local) O ID do documento da mensagem.
 */
data class ChatMessage(
    // Propriedades que vêm do Firestore
    val text: String = "",
    val userName: String = "",
    val userID: String = "",
    val timestamp: Timestamp = Timestamp.now(), // <-- Esta linha precisava do import

    // Propriedades calculadas localmente (não salvas no Firestore)
    // Usamos @get:PropertyName para dizer ao Firestore para ignorar estes campos
    @get:PropertyName("isCurrentUser")
    @set:PropertyName("isCurrentUser")
    var isCurrentUser: Boolean = false,

    @get:PropertyName("id")
    @set:PropertyName("id")
    var id: String = ""
)

/**
 * Representa um item de conteúdo educacional.
 * Usa um 'id' String para fácil comparação com o Set de completos.
 */
data class ConteudoEducacional(
    val id: String = UUID.randomUUID().toString(), // Gera um ID único
    val titulo: String,
    val subtitulo: String,
    val descricaoCurta: String,
    val icone: String,
    val corHex: Long, // Cor como um Long (ex: 0xFF4CA640)
    val categoria: String,
    val nivel: String,
    val link: String? = null,
    val isMandatoryFor: List<UserRole> = emptyList()
)

/**
 * Enum para os papéis de usuário.
 */
enum class UserRole(val roleName: String) {
    ESTUDANTE("Estudante"),
    EDUCADOR("Educador"),
    ADMIN("Admin");

    companion object {
        /**
         * Função para converter a String do Firestore (ex: "Estudante")
         * de volta para o Enum (ex: UserRole.ESTUDANTE).
         */
        fun fromString(roleName: String): UserRole {
            // .entries.find { ... } é a forma moderna de .values().find { ... }
            return entries.find { it.roleName == roleName } ?: ESTUDANTE
        }
    }
}