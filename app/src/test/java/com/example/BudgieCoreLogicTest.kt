package com.example

import com.example.data.*
import com.example.ui.screens.escapeCsvCell
import com.example.ui.screens.formatAmount
import com.example.ui.screens.isValidSingleEmoji
import com.example.ui.screens.suggestEmoji
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

private class FakeBudgieDao : BudgieDao {
    private var nextAccId = 1
    private var nextCatId = 1
    private var nextTxId = 1
    private var nextBudgetId = 1
    private var nextGoalId = 1
    private var nextPlannedId = 1

    val accountsFlow = MutableStateFlow<List<Account>>(emptyList())
    val catsFlow = MutableStateFlow<List<Category>>(emptyList())
    val txsFlow = MutableStateFlow<List<Transaction>>(emptyList())
    val budgetsFlow = MutableStateFlow<List<Budget>>(emptyList())
    val goalsFlow = MutableStateFlow<List<SavingsGoal>>(emptyList())
    val plannedFlow = MutableStateFlow<List<PlannedTransaction>>(emptyList())

    override fun getAllAccounts(): Flow<List<Account>> = accountsFlow
    override suspend fun insertAccount(account: Account): Long {
        val id = if (account.id == 0) nextAccId++ else account.id
        accountsFlow.value = accountsFlow.value.filterNot { it.id == id } + account.copy(id = id)
        return id.toLong()
    }
    override suspend fun updateAccount(account: Account) {
        accountsFlow.value = accountsFlow.value.map { if (it.id == account.id) account else it }
    }
    override suspend fun deleteAccount(account: Account) {
        accountsFlow.value = accountsFlow.value.filterNot { it.id == account.id }
    }
    override suspend fun getAccountById(id: Int): Account? = accountsFlow.value.find { it.id == id }

    override fun getAllTransactions(): Flow<List<Transaction>> = txsFlow
    override suspend fun insertTransaction(transaction: Transaction): Long {
        val id = if (transaction.id == 0) nextTxId++ else transaction.id
        txsFlow.value = txsFlow.value.filterNot { it.id == id } + transaction.copy(id = id)
        return id.toLong()
    }
    override suspend fun updateTransaction(transaction: Transaction) {
        txsFlow.value = txsFlow.value.map { if (it.id == transaction.id) transaction else it }
    }
    override suspend fun deleteTransaction(transaction: Transaction) {
        txsFlow.value = txsFlow.value.filterNot { it.id == transaction.id }
    }

    override fun getAllCategories(): Flow<List<Category>> = catsFlow
    override suspend fun insertCategory(category: Category): Long {
        val id = if (category.id == 0) nextCatId++ else category.id
        catsFlow.value = catsFlow.value.filterNot { it.id == id } + category.copy(id = id)
        return id.toLong()
    }
    override suspend fun updateCategory(category: Category) {
        catsFlow.value = catsFlow.value.map { if (it.id == category.id) category else it }
    }
    override suspend fun deleteCategory(category: Category) {
        catsFlow.value = catsFlow.value.filterNot { it.id == category.id }
    }

    override fun getAllBudgets(): Flow<List<Budget>> = budgetsFlow
    override suspend fun insertBudget(budget: Budget): Long {
        val id = if (budget.id == 0) nextBudgetId++ else budget.id
        budgetsFlow.value = budgetsFlow.value.filterNot { it.id == id } + budget.copy(id = id)
        return id.toLong()
    }
    override suspend fun updateBudget(budget: Budget) {
        budgetsFlow.value = budgetsFlow.value.map { if (it.id == budget.id) budget else it }
    }
    override suspend fun deleteBudget(budget: Budget) {
        budgetsFlow.value = budgetsFlow.value.filterNot { it.id == budget.id }
    }

    override fun getAllSavingsGoals(): Flow<List<SavingsGoal>> = goalsFlow
    override suspend fun insertSavingsGoal(goal: SavingsGoal): Long {
        val id = if (goal.id == 0) nextGoalId++ else goal.id
        goalsFlow.value = goalsFlow.value.filterNot { it.id == id } + goal.copy(id = id)
        return id.toLong()
    }
    override suspend fun updateSavingsGoal(goal: SavingsGoal) {
        goalsFlow.value = goalsFlow.value.map { if (it.id == goal.id) goal else it }
    }
    override suspend fun deleteSavingsGoal(goal: SavingsGoal) {
        goalsFlow.value = goalsFlow.value.filterNot { it.id == goal.id }
    }

    override fun getAllPlannedTransactions(): Flow<List<PlannedTransaction>> = plannedFlow
    override suspend fun insertPlannedTransaction(planned: PlannedTransaction): Long {
        val id = if (planned.id == 0) nextPlannedId++ else planned.id
        plannedFlow.value = plannedFlow.value.filterNot { it.id == id } + planned.copy(id = id)
        return id.toLong()
    }
    override suspend fun updatePlannedTransaction(planned: PlannedTransaction) {
        plannedFlow.value = plannedFlow.value.map { if (it.id == planned.id) planned else it }
    }
    override suspend fun deletePlannedTransaction(planned: PlannedTransaction) {
        plannedFlow.value = plannedFlow.value.filterNot { it.id == planned.id }
    }

    override suspend fun clearAccounts() { accountsFlow.value = emptyList() }
    override suspend fun clearTransactions() { txsFlow.value = emptyList() }
    override suspend fun clearBudgets() { budgetsFlow.value = emptyList() }
    override suspend fun clearSavingsGoals() { goalsFlow.value = emptyList() }
    override suspend fun clearPlannedTransactions() { plannedFlow.value = emptyList() }
    override suspend fun clearCategories() { catsFlow.value = emptyList() }
}

class BudgieCoreLogicTest {

    @Test
    fun escapeCsvCell_escapesQuotesNewlinesAndFormulaInjection() {
        assertEquals("\"Coffee\"", escapeCsvCell("Coffee"))
        assertEquals("\"She said \"\"hi\"\"\"", escapeCsvCell("She said \"hi\""))
        assertEquals("\"Line1 Line2\"", escapeCsvCell("Line1\r\nLine2"))
        assertEquals("\"'=SUM(A1:A2)\"", escapeCsvCell("=SUM(A1:A2)"))
        assertEquals("\"'+cmd|'/C calc'!A0\"", escapeCsvCell("+cmd|'/C calc'!A0"))
        assertEquals("\"'-100\"", escapeCsvCell("-100"))
        assertEquals("\"'@formula\"", escapeCsvCell("@formula"))
    }

    @Test
    fun formatAmount_handlesSingleAndMultiCharCurrencySymbols() {
        assertEquals("€1.234,50", 1234.5.formatAmount("€"))
        assertEquals("\$1.234,50", 1234.5.formatAmount("$"))
        assertEquals("CHF 1.234,50", 1234.5.formatAmount("CHF"))
        assertEquals("CA\$50,00", 50.0.formatAmount("CA$"))
    }

    @Test
    fun emojiHelpers_validateAndSuggestCorrectly() {
        assertTrue(isValidSingleEmoji("🍕"))
        assertFalse(isValidSingleEmoji(""))
        assertFalse(isValidSingleEmoji("abc"))
        assertFalse(isValidSingleEmoji("🍕🍔"))
        assertEquals("🍕", suggestEmoji("Pizza con amici"))
        assertEquals("⛽", suggestEmoji("Benzina"))
    }

    @Test
    fun repository_atomicTransactionsUpdateUpdateAndDeleteBalancesCorrectly() = runTest {
        val dao = FakeBudgieDao()
        val repo = BudgieRepository(dao)
        val bankId = repo.insertAccount(Account(name = "Bank", type = "Bank", balance = 1000.0)).toInt()
        val cashId = repo.insertAccount(Account(name = "Cash", type = "Cash", balance = 100.0)).toInt()

        // Expense
        repo.addTransactionAtomically(
            Transaction(title = "Dinner", amount = 50.0, type = "Expense", sourceAccountId = bankId)
        )
        assertEquals(950.0, repo.getAccountById(bankId)!!.balance, 0.001)

        // Update expense -> transfer
        val oldTx = repo.allTransactions.first().first()
        val newTx = oldTx.copy(type = "Transfer", amount = 200.0, destinationAccountId = cashId)
        repo.updateTransactionAtomically(newTx = newTx, oldTx = oldTx)
        assertEquals(800.0, repo.getAccountById(bankId)!!.balance, 0.001)
        assertEquals(300.0, repo.getAccountById(cashId)!!.balance, 0.001)

        // Delete transfer
        repo.deleteTransactionAtomically(newTx)
        assertEquals(1000.0, repo.getAccountById(bankId)!!.balance, 0.001)
        assertEquals(100.0, repo.getAccountById(cashId)!!.balance, 0.001)
        assertTrue(repo.allTransactions.first().isEmpty())
    }

    @Test
    fun repository_replaceAllDataFromBackup_replacesAndRestoresGoalsAndVirtualTx() = runTest {
        val dao = FakeBudgieDao()
        val repo = BudgieRepository(dao)

        // Existing data that must NOT be duplicated after restore
        repo.insertAccount(Account(name = "OldAccount", type = "Bank", balance = 999.0))
        repo.insertSavingsGoal(SavingsGoal(name = "OldGoal", targetAmount = 500.0, deadline = "2026-12-31"))

        val backup = BudgieBackup(
            schemaVersion = 2,
            accounts = listOf(Account(id = 42, name = "Main", type = "Bank", balance = 1500.0)),
            categories = listOf(
                Category(id = 10, name = "Food", iconEmoji = "🍕", parentCategoryId = null),
                Category(id = 11, name = "Pizza", iconEmoji = "🍕", parentCategoryId = 10)
            ),
            transactions = listOf(
                Transaction(id = 1, title = "Margherita", amount = 12.0, type = "Expense", categoryId = 11, sourceAccountId = 42),
                Transaction(id = 2, title = "Accantonamento obiettivi", amount = 100.0, type = "VirtualSaving", sourceAccountId = 42, savingsGoalId = 7),
                Transaction(id = 3, title = "InvalidNegative", amount = -5.0, type = "Expense", sourceAccountId = 42),
                Transaction(id = 4, title = "InvalidNaN", amount = Double.NaN, type = "Expense", sourceAccountId = 42)
            ),
            budgets = listOf(
                Budget(id = 1, categoryId = 10, subCategoryId = 11, accountId = 42, amountLimit = 200.0, period = "Monthly")
            ),
            savingsGoals = listOf(
                SavingsGoal(id = 7, name = "Vacation", targetAmount = 1000.0, currentAmount = 100.0, deadline = "2027-07-01")
            ),
            plannedTransactions = emptyList()
        )

        repo.replaceAllDataFromBackup(backup)

        val accounts = repo.allAccounts.first()
        assertEquals(1, accounts.size)
        assertEquals("Main", accounts.first().name)
        val newAccId = accounts.first().id

        val goals = repo.allSavingsGoals.first()
        assertEquals(1, goals.size)
        assertEquals("Vacation", goals.first().name)
        val newGoalId = goals.first().id

        val txs = repo.allTransactions.first()
        assertEquals(2, txs.size)
        val virtualTx = txs.first { it.type == "VirtualSaving" }
        assertEquals(newAccId, virtualTx.sourceAccountId)
        assertEquals(newGoalId, virtualTx.savingsGoalId)

        val budgets = repo.allBudgets.first()
        assertEquals(1, budgets.size)
        assertEquals(newAccId, budgets.first().accountId)
    }

    @Test
    fun backup_deserializesLegacyV1JsonWithoutSchemaVersion() {
        val legacyJson = """
            {
              "accounts": [{"id":1,"name":"Cash","type":"Cash","balance":50.0,"isIncludedInTotal":true}],
              "categories": [],
              "transactions": [],
              "budgets": [],
              "savingsGoals": [],
              "plannedTransactions": []
            }
        """.trimIndent()
        val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
        val backup = moshi.adapter(BudgieBackup::class.java).fromJson(legacyJson)
        assertNotNull(backup)
        assertEquals(2, backup!!.schemaVersion)
        assertEquals(1, backup.accounts.size)
        assertEquals("Cash", backup.accounts.first().name)
    }
}
