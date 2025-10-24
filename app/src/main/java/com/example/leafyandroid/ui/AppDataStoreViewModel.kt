package com.example.leafyandroid.ui

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Timestamp
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Date
import androidx.navigation.NavController
import android.util.Log

// O ViewModel deve ser uma classe completa
class AppDataStoreViewModel : ViewModel() {

    // Instâncias do Firebase
    val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    // Listeners
    private var chatListenerRegistration: ListenerRegistration? = null
    private var userProfileListenerRegistration: ListenerRegistration? = null

    // =========================================================================
    // 1. VARIÁVEIS DE ESTADO (Substituindo @Published)
    // =========================================================================

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile

    val _userRole = MutableStateFlow<UserRole?>(null)
    val userRole: StateFlow<UserRole?> = _userRole

    private val _userName = MutableStateFlow("Visitante")
    val userName: StateFlow<String> = _userName

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages

    private val _conteudos = MutableStateFlow(carregarConteudosIniciais())
    val conteudos: StateFlow<List<ConteudoEducacional>> = _conteudos

    private val _conteudosCompletos = MutableStateFlow<Set<String>>(emptySet())
    val conteudosCompletos: StateFlow<Set<String>> = _conteudosCompletos

    // =========================================================================
    // 2. INICIALIZAÇÃO E LISTENERS
    // =========================================================================

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            if (user != null) {
                listenToUserProfile(userID = user.uid)
                listenToChatMessages()
            } else {
                stopListening()
                _userProfile.value = null
                _userRole.value = null
                _userName.value = "Visitante"
                _chatMessages.value = emptyList()
            }
        }
    }

    fun listenToUserProfile(userID: String) {
        userProfileListenerRegistration?.remove()

        userProfileListenerRegistration = db.collection("users").document(userID)
            .addSnapshotListener { documentSnapshot, error ->
                if (error != null) {
                    Log.e("LeafyApp", "Erro ao buscar perfil: ${error.localizedMessage}")
                    return@addSnapshotListener
                }

                if (documentSnapshot != null && documentSnapshot.exists()) {
                    val data = documentSnapshot.data
                    val name = data?.get("name") as? String ?: "Usuário Desconhecido"
                    val roleString = data?.get("role") as? String ?: UserRole.ESTUDANTE.roleName
                    val profileImageURL = data?.get("profileImageURL") as? String

                    val role = UserRole.fromString(roleString)
                    val profile = UserProfile(
                        id = documentSnapshot.id,
                        name = name,
                        role = roleString,
                        profileImageURL = profileImageURL
                    )

                    _userProfile.value = profile
                    _userName.value = profile.name
                    _userRole.value = role
                }
            }
    }

    fun listenToChatMessages() {
        chatListenerRegistration?.remove()

        chatListenerRegistration = db.collection("chatMessages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .limit(50)
            .addSnapshotListener { querySnapshot, error ->
                if (error != null) {
                    Log.e("LeafyApp", "Erro ao buscar mensagens: ${error.localizedMessage}")
                    return@addSnapshotListener
                }

                val messages = querySnapshot?.documents?.mapNotNull { document ->
                    val data = document.data
                    val userID = data["userID"] as? String ?: ""

                    val chatMessage = ChatMessage(
                        id = document.id,
                        text = data["text"] as? String ?: "",
                        userName = data["userName"] as? String ?: "Anônimo",
                        userID = userID,
                        timestamp = data["timestamp"] as? Timestamp ?: Timestamp.now()
                    )
                    chatMessage.isCurrentUser = (userID == auth.currentUser?.uid)
                    chatMessage
                } ?: emptyList()

                _chatMessages.value = messages
            }
    }

    fun stopListening() {
        chatListenerRegistration?.remove()
        userProfileListenerRegistration?.remove()
    }

    // =========================================================================
    // 3. FUNÇÕES DE AÇÃO
    // =========================================================================

    fun setRoleAndNavigate(role: UserRole, navController: NavController) {
        _userRole.value = role
        navController.navigate(Screen.Login.route)
    }

    fun sendMessage(text: String) {
        if (text.trim().isEmpty()) return

        val userID = auth.currentUser?.uid ?: return
        val currentUserName = _userProfile.value?.name ?: return

        val messageData = hashMapOf(
            "text" to text,
            "userName" to currentUserName,
            "userID" to userID,
            "timestamp" to Timestamp(Date())
        )

        db.collection("chatMessages").add(messageData)
            .addOnFailureListener { e -> Log.e("LeafyApp", "Erro ao enviar mensagem: ${e.localizedMessage}") }
    }

    fun createUserProfile(userID: String, name: String, role: UserRole) {
        val profileData = hashMapOf(
            "name" to name,
            "role" to role.roleName,
            "profileImageURL" to null
        )

        db.collection("users").document(userID).set(profileData)
            .addOnSuccessListener { Log.d("LeafyApp", "Perfil inicial criado para o usuário $userID") }
            .addOnFailureListener { e -> Log.e("LeafyApp", "Erro ao criar perfil inicial: $e") }
    }

    fun updateUserName(newName: String) {
        val userID = auth.currentUser?.uid ?: return
        if (_userProfile.value == null) return

        db.collection("users").document(userID).update("name", newName)
            .addOnFailureListener { e -> Log.e("LeafyApp", "Erro ao atualizar nome no Firestore: $e") }

        val user = auth.currentUser
        if (user != null) {
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(newName)
                .build()
            user.updateProfile(profileUpdates)
                .addOnFailureListener { e -> Log.e("LeafyApp", "Erro ao atualizar DisplayName no Auth: $e") }
        }
    }

    fun updateProfileImage(imageData: ByteArray) {
        val userID = auth.currentUser?.uid ?: return

        val storageRef = storage.reference.child("profileImages/${userID}.jpg")

        storageRef.putBytes(imageData)
            .addOnSuccessListener {
                storageRef.downloadUrl.addOnSuccessListener { uri ->
                    val downloadURL = uri.toString()
                    db.collection("users").document(userID).update("profileImageURL", downloadURL)
                        .addOnFailureListener { e -> Log.e("LeafyApp", "Erro ao salvar URL no Firestore: $e") }
                }
            }
            .addOnFailureListener { e -> Log.e("LeafyApp", "Erro ao fazer upload da imagem: ${e.localizedMessage}") }
    }

    fun toggleCompletion(item: ConteudoEducacional) {
        val currentSet = _conteudosCompletos.value.toMutableSet()
        if (currentSet.contains(item.id)) {
            currentSet.remove(item.id)
        } else {
            currentSet.add(item.id)
        }
        _conteudosCompletos.value = currentSet
    }

    // =========================================================================
    // 4. DADOS ESTÁTICOS
    // =========================================================================

    private fun carregarConteudosIniciais(): List<ConteudoEducacional> {
        val corFolhaClaraHex = 0xFF4CA640
        val corDestaqueHex = 0xFFF2B24C
        val corTerraHex = 0xFF33260D
        val corPinkHex = 0xFFF205B6
        val corIndigoHex = 0xFF4B0082
        val corOrangeHex = 0xFFFFA500
        val corBlueHex = 0xFF0000FF
        val corCyanHex = 0xFF00FFFF
        val corGrayHex = 0xFF808080
        val corPurpleHex = 0xFF800080
        val corRedHex = 0xFFFF0000
        val corTealHex = 0xFF008080

        return listOf(
            ConteudoEducacional(titulo = "Missões e Valores", subtitulo = "Módulo Obrigatório", descricaoCurta = "Conheça os pilares da plataforma Leafy.", icone = "heart_fill", corHex = corPinkHex, categoria = "Institucional", nivel = "Todos", isMandatoryFor = listOf(UserRole.ESTUDANTE, UserRole.EDUCADOR)),
            ConteudoEducacional(titulo = "Compreender o Mercado Sustentável", subtitulo = "Módulo Obrigatório", descricaoCurta = "Sustentabilidade e o futuro profissional.", icone = "briefcase_fill", corHex = corIndigoHex, categoria = "Carreira", nivel = "Iniciante", isMandatoryFor = listOf(UserRole.ESTUDANTE)),
            ConteudoEducacional(titulo = "Clima e Sustentabilidade", subtitulo = "Trilha Essencial", descricaoCurta = "Entenda as mudanças climáticas e ações locais.", icone = "cloud_sun_rain_fill", corHex = corOrangeHex, categoria = "Curso", nivel = "Iniciante"),
            ConteudoEducacional(titulo = "Hortas Urbanas e Permacultura", subtitulo = "Curso Prático", descricaoCurta = "Guia completo de plantio em pequenos espaços.", icone = "leaf_fill", corHex = corFolhaClaraHex, categoria = "Curso", nivel = "Iniciante"),
            ConteudoEducacional(titulo = "Reciclagem e Economia Circular", subtitulo = "Curso Completo", descricaoCurta = "Técnicas e a economia circular.", icone = "arrow_triangle_2_circlepath", corHex = corBlueHex, categoria = "Curso", nivel = "Avançado"),
            ConteudoEducacional(titulo = "Energias Renováveis do Futuro", subtitulo = "Curso Técnico", descricaoCurta = "Explore a energia solar, eólica e outras fontes limpas.", icone = "wind", corHex = corCyanHex, categoria = "Curso", nivel = "Avançado"),
            ConteudoEducacional(titulo = "Guia de Compostagem Caseira", subtitulo = "E-book Gratuito", descricaoCurta = "Transforme resíduos orgânicos em adubo de alta qualidade.", icone = "book_closed_fill", corHex = corTerraHex, categoria = "Ebook", nivel = "Iniciante", link = "https://www.infoteca.cnptia.embrapa.br/infoteca/bitstream/doc/1019253/1/cartilhacompostagem.pdf"),
            ConteudoEducacional(titulo = "Manual Completo do Lixo Zero", subtitulo = "E-book Completo", descricaoCurta = "Um guia com os princípios para reduzir sua geração de lixo.", icone = "trash_slash_fill", corHex = corGrayHex, categoria = "Ebook", nivel = "Avançado"),
            ConteudoEducacional(titulo = "5 Atitudes para um Planeta Mais Saudável", subtitulo = "Artigo da Comunidade", descricaoCurta = "Pequenas mudanças de hábito que fazem a diferença.", icone = "newspaper_fill", corHex = corPurpleHex, categoria = "Artigo", nivel = "Todos", autor = "Equipe Leafy"),
            ConteudoEducacional(titulo = "A Importância Vital das Abelhas", subtitulo = "Artigo Científico", descricaoCurta = "Entenda o papel vital dos polinizadores no nosso ecossistema.", icone = "ladybug_fill", corHex = corRedHex, categoria = "Artigo", nivel = "Intermediário", autor = "Dr. Silva"),
            ConteudoEducacional(titulo = "Como Montar sua Horta Vertical", subtitulo = "Vídeo Tutorial", descricaoCurta = "Passo a passo para criar uma horta em apartamentos.", icone = "video_fill", corHex = corTealHex, categoria = "Video", nivel = "Iniciante", duracao = "12 min"),
            ConteudoEducacional(titulo = "Documentário: Oceanos de Plástico", subtitulo = "Documentário Impactante", descricaoCurta = "Uma visão aprofundada sobre a poluição marinha.", icone = "film_fill", corHex = corBlueHex, categoria = "Video", nivel = "Todos", duracao = "45 min")
        )
    }

    override fun onCleared() {
        super.onCleared()
        stopListening()
    }
}