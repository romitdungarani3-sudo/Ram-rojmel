package com.romit.ramrojmel.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.romit.ramrojmel.data.db.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class RojmelViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = RojmelDatabase.getInstance(application).dao()

    val transactions = dao.getAllTransactions().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val wallets = dao.getAllWallets().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val budgets = dao.getAllBudgets().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val loans = dao.getAllLoans().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val chitFunds = dao.getAllChitFunds().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currencySymbol = MutableStateFlow("₹")
    val currencySymbol: StateFlow<String> = _currencySymbol.asStateFlow()

    init {
        viewModelScope.launch {
            if (dao.getAllWallets().first().isEmpty()) {
                dao.insertWallet(WalletEntity(name = "Cash / રોકડ", balance = 0.0))
                dao.insertWallet(WalletEntity(name = "Bank / બેંક", balance = 0.0))
            }
            val currentMonth = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
            if (dao.getAllBudgets().first().isEmpty()) {
                dao.insertBudget(BudgetEntity(category = "ALL", monthlyLimit = 25000.0, monthYear = currentMonth))
            }
        }
    }

    fun setCurrency(symbol: String) { _currencySymbol.value = symbol }

    fun addTransaction(amount: Double, type: TxType, category: String, note: String, isRecurring: Boolean = false) {
        viewModelScope.launch {
            dao.insertTransaction(TransactionEntity(amount = amount, type = type, category = category, note = note, isRecurring = isRecurring))
        }
    }

    fun addLoan(person: String, amount: Double, isLentByMe: Boolean, note: String) {
        viewModelScope.launch {
            dao.insertLoan(LoanEntity(personName = person, amount = amount, isLentByMe = isLentByMe, note = note))
        }
    }

    fun addChitFund(name: String, installment: Double, totalMonths: Int, paidMonths: Int) {
        viewModelScope.launch {
            dao.insertChitFund(ChitFundEntity(groupName = name, monthlyInstallment = installment, totalMonths = totalMonths, paidMonths = paidMonths))
        }
    }
}
