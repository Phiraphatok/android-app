package com.yourapp.moneyonred.viewmodel

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yourapp.moneyonred.database.AppDatabase
import com.yourapp.moneyonred.database.PocketEntity
import com.yourapp.moneyonred.database.PocketModel
import com.yourapp.moneyonred.database.TransactionEntity
import com.yourapp.moneyonred.database.TransactionModel
import com.yourapp.moneyonred.service.FirestoreService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val CardYellow = Color(0xFFFFF8E1)
private val CardCream  = Color(0xFFFFFBF0)
private val CardAmber  = Color(0xFFFFF3CD)

private val colorPool  = listOf(CardYellow, CardCream, CardAmber)
private val colorHexPool = listOf(0xFFFFF8E1L, 0xFFFFFBF0L, 0xFFFFF3CDL)

fun Long.toColor() = Color(this.toInt().toLong() or 0xFF000000)
fun Color.toHex(): Long = (value shr 32).toLong()

data class PocketItemUi(
    val id: String,
    val name: String,
    val amount: String,
    val emoji: String,
    val bgColor: Color,
    val imageUri: String? = null
)

enum class NotiType { TRANSFER, TOPUP, WITHDRAW }

data class TransferNotification(
    val id: String = System.currentTimeMillis().toString(),
    val fromId: String,
    val toId: String,
    val fromName: String,
    val toName: String,
    val amount: Double,
    val time: String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
    val type: NotiType = NotiType.TRANSFER
)

data class HomeUiState(
    val userName: String                          = "BABABOI",
    val cashboxName: String                       = "Cashbox",
    val cashboxAmount: String                     = "0.00 บาท",
    val incomeAmount: String                      = "3,000",
    val expenseAmount: String                     = "1,724",
    val myPockets: List<PocketItemUi>             = emptyList(),
    val sharedPockets: List<PocketItemUi>         = emptyList(),
    val cardSizeIsLarge: Boolean                  = true,
    val isLoading: Boolean                        = true,
    val errorMessage: String?                     = null,
    val totalBalance: String                      = "0.00",
    val notifications: List<TransferNotification> = emptyList()
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val db         = AppDatabase.getInstance(application)
    private val pocketDao  = db.pocketDao()
    private val txDao      = db.transactionDao()

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init { loadFromDb() }

    private fun loadFromDb() {
        viewModelScope.launch {
            val cashboxEntity  = pocketDao.getCashbox()
            val myEntities     = pocketDao.getMyPockets().filter { it.id != "cashbox" }
            val sharedEntities = pocketDao.getSharedPockets()
            val txEntities     = txDao.getAll()

            if (cashboxEntity == null && myEntities.isEmpty()) {
                seedDefaultData()
                return@launch
            }

            val cashboxName   = cashboxEntity?.name   ?: "Cashbox"
            val cashboxAmount = cashboxEntity?.amount ?: 0.0

            _uiState.update { state ->
                val updated = state.copy(
                    cashboxName   = cashboxName,
                    cashboxAmount = formatAmount(cashboxAmount),
                    myPockets     = myEntities.mapIndexed     { i, e -> e.toUi(i) },
                    sharedPockets = sharedEntities.mapIndexed { i, e -> e.toUi(i) },
                    notifications = txEntities.map { it.toNotification() },
                    isLoading     = false
                )
                updated.copy(totalBalance = calcTotalBalance(updated))
            }
        }
    }

    private suspend fun seedDefaultData() {
        saveCashbox("Cashbox", 0.0)
        loadFromDb()
    }

    private fun calcTotalBalance(state: HomeUiState): String {
        val cashbox  = parseAmount(state.cashboxAmount)
        val myTotal  = state.myPockets.sumOf     { parseAmount(it.amount) }
        val shrTotal = state.sharedPockets.sumOf { parseAmount(it.amount) }
        return "%,.2f".format(cashbox + myTotal + shrTotal)
    }

    // ── Save Helpers (Updated to Sync with Firebase) ────────

    private suspend fun savePocket(pocket: PocketItemUi, isShared: Boolean) {
        val entity = PocketEntity(
            id       = pocket.id,
            name     = pocket.name,
            amount   = parseAmount(pocket.amount),
            emoji    = pocket.emoji,
            isShared = isShared,
            imageUri = pocket.imageUri
        )
        pocketDao.upsert(entity)
        FirestoreService.savePocket(entity.toFirestoreModel())
    }

    private suspend fun saveCashbox(name: String, amount: Double) {
        val entity = PocketEntity("cashbox", name, amount, "💰", false)
        pocketDao.upsert(entity)
        FirestoreService.savePocket(entity.toFirestoreModel())
    }

    private suspend fun saveTx(noti: TransferNotification) {
        val entity = TransactionEntity(
            id       = noti.id,
            fromId   = noti.fromId,
            toId     = noti.toId,
            fromName = noti.fromName,
            toName   = noti.toName,
            amount   = noti.amount,
            time     = noti.time,
            type     = noti.type.name
        )
        txDao.insert(entity)
        FirestoreService.saveTransaction(entity.toFirestoreModel())
    }

    private fun updateWithBalance(transform: (HomeUiState) -> HomeUiState) {
        _uiState.update { current ->
            val updated = transform(current)
            updated.copy(totalBalance = calcTotalBalance(updated))
        }
    }

    // ── Public functions ──────────────────────────────────

    fun addMyPocketWithData(item: PocketItemUi) {
        updateWithBalance { it.copy(myPockets = it.myPockets + item) }
        viewModelScope.launch { savePocket(item, false) }
    }

    fun addSharedPocketWithData(item: PocketItemUi) {
        updateWithBalance { it.copy(sharedPockets = it.sharedPockets + item) }
        viewModelScope.launch { savePocket(item, true) }
    }

    fun toggleCardSize() {
        _uiState.update { it.copy(cardSizeIsLarge = !it.cardSizeIsLarge) }
    }

    fun renamePocket(pocketId: String, newName: String) {
        updateWithBalance { state ->
            state.copy(
                myPockets     = state.myPockets.map     { p -> if (p.id == pocketId) p.copy(name = newName) else p },
                sharedPockets = state.sharedPockets.map { p -> if (p.id == pocketId) p.copy(name = newName) else p }
            )
        }
        viewModelScope.launch {
            val entity = pocketDao.getById(pocketId)
            if (entity != null) {
                val updated = entity.copy(name = newName)
                pocketDao.upsert(updated)
                FirestoreService.savePocket(updated.toFirestoreModel())
            }
        }
    }

    fun renameCashbox(newName: String) {
        _uiState.update { it.copy(cashboxName = newName) }
        viewModelScope.launch { saveCashbox(newName, parseAmount(_uiState.value.cashboxAmount)) }
    }

    fun deletePocket(pocketId: String) {
        updateWithBalance { state ->
            state.copy(
                myPockets     = state.myPockets.filter     { it.id != pocketId },
                sharedPockets = state.sharedPockets.filter { it.id != pocketId }
            )
        }
        viewModelScope.launch { pocketDao.deleteById(pocketId) }
        // TODO: ในอนาคตอาจเพิ่ม FirestoreService.deletePocket(pocketId)
    }

    fun topUpCashbox(amount: Double) {
        val noti = TransferNotification(
            fromId   = "external",
            toId     = "cashbox",
            fromName = "เติมเงิน",
            toName   = _uiState.value.cashboxName,
            amount   = amount,
            type     = NotiType.TOPUP
        )
        updateWithBalance { state ->
            val newAmt = parseAmount(state.cashboxAmount) + amount
            state.copy(
                cashboxAmount = formatAmount(newAmt),
                notifications = listOf(noti) + state.notifications
            )
        }
        viewModelScope.launch {
            saveTx(noti)
            saveCashbox(_uiState.value.cashboxName, parseAmount(_uiState.value.cashboxAmount))
        }
    }

    fun withdrawFromPocket(pocketId: String, amount: Double, note: String = "") {
        val state = _uiState.value
        val pocketName = when (pocketId) {
            "cashbox" -> state.cashboxName
            else -> (state.myPockets + state.sharedPockets).find { it.id == pocketId }?.name ?: return
        }
        val current = when (pocketId) {
            "cashbox" -> parseAmount(state.cashboxAmount)
            else -> parseAmount((state.myPockets + state.sharedPockets).find { it.id == pocketId }?.amount ?: "0")
        }
        if (current < amount) {
            _uiState.update { it.copy(errorMessage = "ยอดเงินไม่เพียงพอ") }
            return
        }
        val noti = TransferNotification(
            fromId   = pocketId,
            toId     = "external",
            fromName = pocketName,
            toName   = "ถอนออกจากแอป",
            amount   = amount,
            type     = NotiType.WITHDRAW
        )
        updateWithBalance { s ->
            s.copy(
                cashboxAmount = if (pocketId == "cashbox") formatAmount(parseAmount(s.cashboxAmount) - amount) else s.cashboxAmount,
                myPockets     = s.myPockets.map     { p -> if (p.id == pocketId) p.copy(amount = formatAmount(parseAmount(p.amount) - amount)) else p },
                sharedPockets = s.sharedPockets.map { p -> if (p.id == pocketId) p.copy(amount = formatAmount(parseAmount(p.amount) - amount)) else p },
                notifications = listOf(noti) + s.notifications
            )
        }
        viewModelScope.launch {
            saveTx(noti)
            val updated = _uiState.value
            if (pocketId == "cashbox") {
                saveCashbox(updated.cashboxName, parseAmount(updated.cashboxAmount))
            } else {
                val pocket = (updated.myPockets + updated.sharedPockets).find { it.id == pocketId }
                if (pocket != null) {
                    val isShared = updated.sharedPockets.any { it.id == pocketId }
                    savePocket(pocket, isShared)
                }
            }
        }
    }

    fun transferFromAny(fromId: String, toId: String, amount: Double) {
        val state = _uiState.value
        val allPockets = listOf(PocketItemUi("cashbox", state.cashboxName, state.cashboxAmount, "💰", CardYellow)) +
                         state.myPockets + state.sharedPockets

        val fromPocket = allPockets.find { it.id == fromId }
        val toPocket   = allPockets.find { it.id == toId }
        val fromAmount = parseAmount(fromPocket?.amount ?: "0")

        if (fromAmount < amount) {
            _uiState.update { it.copy(errorMessage = "ยอดเงินไม่เพียงพอ") }
            return
        }

        val newFromAmount = fromAmount - amount
        val newToAmount   = parseAmount(toPocket?.amount ?: "0") + amount

        val noti = TransferNotification(
            fromId   = fromId,
            toId     = toId,
            fromName = fromPocket?.name ?: "Cashbox",
            toName   = toPocket?.name   ?: "Cashbox",
            amount   = amount
        )

        updateWithBalance { s ->
            var updated = s
            updated = when (fromId) {
                "cashbox" -> updated.copy(cashboxAmount = formatAmount(newFromAmount))
                else -> updated.copy(
                    myPockets     = updated.myPockets.map     { p -> if (p.id == fromId) p.copy(amount = formatAmount(newFromAmount)) else p },
                    sharedPockets = updated.sharedPockets.map { p -> if (p.id == fromId) p.copy(amount = formatAmount(newFromAmount)) else p }
                )
            }
            updated = when (toId) {
                "cashbox" -> updated.copy(cashboxAmount = formatAmount(newToAmount))
                else -> updated.copy(
                    myPockets     = updated.myPockets.map     { p -> if (p.id == toId) p.copy(amount = formatAmount(newToAmount)) else p },
                    sharedPockets = updated.sharedPockets.map { p -> if (p.id == toId) p.copy(amount = formatAmount(newToAmount)) else p }
                )
            }
            updated.copy(errorMessage = null, notifications = listOf(noti) + updated.notifications)
        }

        viewModelScope.launch {
            saveTx(noti)
            val updated = _uiState.value
            if (fromId == "cashbox") saveCashbox(updated.cashboxName, parseAmount(updated.cashboxAmount))
            else {
                val p = (updated.myPockets + updated.sharedPockets).find { it.id == fromId }
                if (p != null) savePocket(p, updated.sharedPockets.any { it.id == fromId })
            }
            if (toId == "cashbox") saveCashbox(updated.cashboxName, parseAmount(updated.cashboxAmount))
            else {
                val p = (updated.myPockets + updated.sharedPockets).find { it.id == toId }
                if (p != null) savePocket(p, updated.sharedPockets.any { it.id == toId })
            }
        }
    }

    fun refresh() { _uiState.update { it.copy(isLoading = false) } }
    fun clearError() { _uiState.update { it.copy(errorMessage = null) } }

    fun parseAmount(s: String) =
        s.replace(",", "").replace(" บาท", "").replace("บาท", "").trim().toDoubleOrNull() ?: 0.0

    private fun formatAmount(v: Double) = "%,.2f บาท".format(v)

    // ── Extension converters ──────────────────────────────
    private fun PocketEntity.toUi(index: Int) = PocketItemUi(
        id       = id,
        name     = name,
        amount   = formatAmount(amount),
        emoji    = emoji,
        bgColor  = colorPool[index % colorPool.size],
        imageUri = imageUri
    )

    private fun TransactionEntity.toNotification() = TransferNotification(
        id       = id,
        fromId   = fromId,
        toId     = toId,
        fromName = fromName,
        toName   = toName,
        amount   = amount,
        time     = time,
        type     = try { NotiType.valueOf(type) } catch(e: Exception) { NotiType.TRANSFER }
    )

    private fun PocketEntity.toFirestoreModel() = PocketModel(
        id = id, name = name, amount = amount, emoji = emoji,
        isShared = isShared, imageUri = imageUri, updatedAt = updatedAt
    )
    
    private fun TransactionEntity.toFirestoreModel() = TransactionModel(
        id = id, fromId = fromId, toId = toId, fromName = fromName,
        toName = toName, amount = amount, time = time, type = type, createdAt = createdAt
    )
}
