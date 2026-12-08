package edu.ap.tobadtoostay.ui.bag

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestoreException
import edu.ap.tobadtoostay.R
import edu.ap.tobadtoostay.data.model.MyBagItem
import edu.ap.tobadtoostay.data.model.MyBags
import edu.ap.tobadtoostay.data.model.ReservationStatus
import edu.ap.tobadtoostay.data.model.StoreReservation
import edu.ap.tobadtoostay.data.repository.BagRepository
import edu.ap.tobadtoostay.data.repository.ReservationRepository
import edu.ap.tobadtoostay.data.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MyBagsUiState(
    val isLoading: Boolean = true,
    val items: List<MyBagItem> = emptyList(),
    val loadError: Int? = null,
    val code: String = "",
    val isChecking: Boolean = false,
    val codeError: Int? = null,
    val collectedTitle: String? = null,
    val collectedQuantity: Int = 0
)

class MyBagsViewModel : ViewModel() {

    private val bagRepository = BagRepository()
    private val reservationRepository = ReservationRepository()
    private val storeId = UserRepository().currentUserId().orEmpty()

    private val _uiState = MutableStateFlow(MyBagsUiState())
    val uiState: StateFlow<MyBagsUiState> = _uiState.asStateFlow()

    private var reservations: List<StoreReservation> = emptyList()
    private var loadJob: Job? = null

    init {
        load()
    }

    fun load() {
        loadJob?.cancel()
        _uiState.update { it.copy(isLoading = true, loadError = null) }
        loadJob = viewModelScope.launch {
            combine(
                bagRepository.observeBagsForStores(listOf(storeId)),
                reservationRepository.observeReservationsOfStore(storeId)
            ) { bags, reservationList ->
                reservations = reservationList
                MyBags.build(bags, reservationList, System.currentTimeMillis())
            }.catch { e ->
                if (e !is FirebaseFirestoreException) throw e
                val message = if (e.code == FirebaseFirestoreException.Code.UNAVAILABLE) {
                    R.string.error_no_internet
                } else {
                    R.string.my_bags_load_error
                }
                _uiState.update { it.copy(isLoading = false, loadError = message) }
            }.collect { items ->
                _uiState.update { it.copy(isLoading = false, items = items, loadError = null) }
            }
        }
    }

    fun onCodeChange(code: String) {
        _uiState.update { it.copy(code = code.uppercase(), codeError = null, collectedTitle = null) }
    }

    /** A scanned QR code holds only the pickup code: fill it in and check it right away. */
    fun onCodeScanned(contents: String) {
        onCodeChange(contents.trim())
        markCollected()
    }

    fun markCollected() {
        val state = _uiState.value
        if (state.isChecking) return

        val code = state.code.trim()
        if (code.isEmpty()) {
            _uiState.update { it.copy(codeError = R.string.code_error_empty) }
            return
        }
        val reservation = reservations.find { it.pickupCode == code && it.status != ReservationStatus.CANCELLED }
        if (reservation == null) {
            _uiState.update { it.copy(codeError = R.string.code_error_not_found) }
            return
        }
        if (reservation.status == ReservationStatus.COLLECTED) {
            _uiState.update { it.copy(codeError = R.string.code_error_already_collected) }
            return
        }

        _uiState.update { it.copy(isChecking = true, codeError = null, collectedTitle = null) }
        viewModelScope.launch {
            try {
                reservationRepository.markCollected(reservation.id)
                val title = state.items.find { it.bag.id == reservation.bagId }?.bag?.title.orEmpty()
                _uiState.update {
                    it.copy(isChecking = false, code = "", collectedTitle = title, collectedQuantity = reservation.quantity)
                }
            } catch (e: FirebaseFirestoreException) {
                val message = if (e.code == FirebaseFirestoreException.Code.UNAVAILABLE) {
                    R.string.error_no_internet
                } else {
                    R.string.code_error_failed
                }
                _uiState.update { it.copy(isChecking = false, codeError = message) }
            }
        }
    }
}
