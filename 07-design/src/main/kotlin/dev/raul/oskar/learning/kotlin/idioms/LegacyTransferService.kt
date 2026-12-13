@file:Suppress("UNCHECKED_CAST", "NAME_SHADOWING", "UNNECESSARY_NOT_NULL_ASSERTION", "unused", "CanBeVal", "JoinDeclarationAndAssignment")

package dev.raul.oskar.learning.kotlin.idioms

import java.text.SimpleDateFormat
import java.util.Optional

// MATERIAL DEL ⚡ (rescate de legado). NO ES UN EJEMPLO A SEGUIR.
//
// Un servicio de transferencias del Banco "portado de Java" por el convertidor del IDE y retocado lo justo para que
// compile: mapas de mapas en vez de tipos, `!!` por todos lados, `var` nullables, estados como cadenas, `Double` para
// tasas, resultados como texto, `Optional`, y una clase dios que valida, convierte, contabiliza, cobra y reporta.
// Su comportamiento (incluidos sus errores) es lo que hay que conservar: primero pruebas de caracterización, después
// el refactor. No lo arregles aquí: cópialo a practice/ y trabaja sobre la copia.
class LegacyTransferService {

    var accounts: HashMap<String, HashMap<String, Any?>>? = HashMap()
    var processed: HashMap<String, String>? = HashMap()
    var journal: ArrayList<String>? = ArrayList()
    var fxRates: HashMap<String, Double>? = HashMap()
    var dailyTotals: HashMap<String, Long>? = HashMap()
    var nextEntryId: Int? = 1
    var feePercent: Double? = 0.5
    var dailyLimitCents: Long? = 500000L
    var auditEnabled: Boolean? = true
    var lastError: String? = null

    init {
        fxRates!!.put("USD", 1.0)
        fxRates!!.put("EUR", 1.08)
        fxRates!!.put("GBP", 1.27)
        fxRates!!.put("MXN", 0.058)
    }

    fun openAccount(id: String?, currency: String?, initial: String?): String {
        lastError = null
        if (id == null || id.trim().length == 0) {
            lastError = "ID_REQUIRED"
            return "ERROR:" + lastError
        }
        if (!id!!.startsWith("ACC-")) {
            lastError = "ID_FORMAT"
            return "ERROR:" + lastError
        }
        if (accounts!!.containsKey(id)) {
            lastError = "DUPLICATE"
            return "ERROR:" + lastError
        }
        if (currency == null || !fxRates!!.containsKey(currency)) {
            lastError = "CURRENCY"
            return "ERROR:" + lastError
        }
        var cents: Long? = null
        try {
            cents = parseCents(initial)
        } catch (e: Exception) {
            lastError = "AMOUNT"
            return "ERROR:" + lastError
        }
        if (cents!! < 0) {
            lastError = "NEGATIVE"
            return "ERROR:" + lastError
        }
        var acc: HashMap<String, Any?> = HashMap()
        acc.put("currency", currency)
        acc.put("balance", cents)
        acc.put("status", "OPEN")
        acc.put("history", ArrayList<String>())
        accounts!!.put(id!!, acc)
        if (auditEnabled!!) journal!!.add("OPEN " + id + " " + currency + " " + cents)
        return "OK"
    }

    fun transfer(key: String?, from: String?, to: String?, amount: String?, currency: String?, day: String?): String {
        lastError = null
        if (key == null) {
            lastError = "KEY_REQUIRED"
            return "ERROR:" + lastError
        }
        if (processed!!.containsKey(key)) {
            return processed!!.get(key)!!
        }
        var result: String? = null
        if (from == null || to == null) {
            result = "ERROR:ACCOUNT_REQUIRED"
        } else if (from == to) {
            result = "ERROR:SAME_ACCOUNT"
        } else if (!accounts!!.containsKey(from)) {
            result = "ERROR:FROM_NOT_FOUND"
        } else if (!accounts!!.containsKey(to)) {
            result = "ERROR:TO_NOT_FOUND"
        } else {
            var src = accounts!!.get(from)!!
            var dst = accounts!!.get(to)!!
            if (src.get("status") != "OPEN") {
                result = "ERROR:FROM_" + src.get("status")
            } else if (dst.get("status") != "OPEN") {
                result = "ERROR:TO_" + dst.get("status")
            } else {
                var cents: Long? = null
                try {
                    cents = parseCents(amount)
                } catch (e: Exception) {
                    cents = null
                }
                if (cents == null || cents!! <= 0) {
                    result = "ERROR:AMOUNT"
                } else if (currency == null || !fxRates!!.containsKey(currency)) {
                    result = "ERROR:CURRENCY"
                } else if (!isValidDay(day)) {
                    result = "ERROR:DAY"
                } else {
                    // Conversión a la moneda de origen pasando por USD, con Double (así estaba)
                    var srcCurrency = src.get("currency") as String
                    var dstCurrency = dst.get("currency") as String
                    var inUsd = cents!!.toDouble() * fxRates!!.get(currency)!!
                    var debitCents = Math.round(inUsd / fxRates!!.get(srcCurrency)!!)
                    var creditCents = Math.round(inUsd / fxRates!!.get(dstCurrency)!!)
                    var fee = Math.round(debitCents * feePercent!! / 100.0)
                    if (src.get("vip") == true) fee = 0
                    var totalDebit = debitCents + fee
                    var dayKey = from + "|" + day
                    var spent = if (dailyTotals!!.containsKey(dayKey)) dailyTotals!!.get(dayKey)!! else 0L
                    var limitInSrc = Math.round(dailyLimitCents!!.toDouble() / fxRates!!.get(srcCurrency)!!)
                    if (spent + debitCents > limitInSrc) {
                        result = "ERROR:DAILY_LIMIT"
                    } else if ((src.get("balance") as Long) < totalDebit) {
                        result = "ERROR:INSUFFICIENT_FUNDS"
                    } else {
                        src.put("balance", (src.get("balance") as Long) - totalDebit)
                        dst.put("balance", (dst.get("balance") as Long) + creditCents)
                        dailyTotals!!.put(dayKey, spent + debitCents)
                        var entry = nextEntryId!!
                        nextEntryId = nextEntryId!! + 1
                        (src.get("history") as ArrayList<String>).add(entry.toString() + " C " + totalDebit)
                        (dst.get("history") as ArrayList<String>).add(entry.toString() + " D " + creditCents)
                        if (auditEnabled!!) {
                            journal!!.add("TRANSFER " + entry + " " + from + "->" + to + " " + debitCents + "+" + fee + " " + srcCurrency + " => " + creditCents + " " + dstCurrency)
                        }
                        result = "OK:" + entry + ":" + totalDebit + ":" + creditCents
                    }
                }
            }
        }
        if (result!!.startsWith("ERROR:")) lastError = result!!.substring(6)
        processed!!.put(key!!, result!!)
        return result!!
    }

    fun freeze(id: String?, reason: String?): String {
        var acc = findAccount(id)
        if (!acc.isPresent) return "ERROR:NOT_FOUND"
        if (acc.get().get("status") == "CLOSED") return "ERROR:CLOSED"
        acc.get().put("status", "FROZEN")
        acc.get().put("reason", reason ?: "")
        if (auditEnabled!!) journal!!.add("FREEZE " + id + " " + reason)
        return "OK"
    }

    fun unfreeze(id: String?): String {
        var acc = findAccount(id)
        if (!acc.isPresent) return "ERROR:NOT_FOUND"
        if (acc.get().get("status") != "FROZEN") return "ERROR:NOT_FROZEN"
        acc.get().put("status", "OPEN")
        acc.get().remove("reason")
        return "OK"
    }

    fun close(id: String?): String {
        var acc = findAccount(id)
        if (!acc.isPresent) return "ERROR:NOT_FOUND"
        if ((acc.get().get("balance") as Long) != 0L) return "ERROR:BALANCE_NOT_ZERO"
        acc.get().put("status", "CLOSED")
        return "OK"
    }

    fun markVip(id: String?, vip: Boolean): String {
        var acc = findAccount(id)
        if (!acc.isPresent) return "ERROR:NOT_FOUND"
        acc.get().put("vip", vip)
        return "OK"
    }

    /** Cobra una comisión mensual fija a toda cuenta abierta con saldo; las que no alcanzan quedan en cero. */
    fun applyMonthlyFee(feeCents: Long?): Int {
        var charged = 0
        for (id in accounts!!.keys.sorted()) {
            var acc = accounts!!.get(id)!!
            if (acc.get("status") != "OPEN" || acc.get("vip") == true) continue
            var balance = acc.get("balance") as Long
            if (balance <= 0) continue
            var fee = if (balance < feeCents!!) balance else feeCents!!
            acc.put("balance", balance - fee)
            charged++
            if (auditEnabled!!) journal!!.add("FEE " + id + " " + fee)
        }
        return charged
    }

    fun balance(id: String?): String {
        var acc = findAccount(id)
        if (!acc.isPresent) return "ERROR:NOT_FOUND"
        return formatCents(acc.get().get("balance") as Long) + " " + acc.get().get("currency")
    }

    fun statement(id: String?): String {
        var acc = findAccount(id)
        if (!acc.isPresent) return "ERROR:NOT_FOUND"
        var sb = StringBuilder()
        sb.append(id).append(" ").append(acc.get().get("status")).append("\n")
        for (line in acc.get().get("history") as ArrayList<String>) {
            var parts = line.split(" ")
            sb.append("  #").append(parts[0]).append(" ").append(if (parts[1] == "D") "+" else "-")
                .append(formatCents(parts[2].toLong())).append("\n")
        }
        sb.append("  saldo ").append(balance(id))
        return sb.toString()
    }

    /** Reporte del día: total transferido por cuenta de origen (en su moneda), ordenado por cuenta. */
    fun dailyReport(day: String?): String {
        var sb = StringBuilder()
        var keys = ArrayList(dailyTotals!!.keys)
        keys.sort()
        for (k in keys) {
            var parts = k.split("|")
            if (parts[1] == day) {
                sb.append(parts[0]).append(";").append(formatCents(dailyTotals!!.get(k)!!)).append("\n")
            }
        }
        return sb.toString()
    }

    fun totalInUsd(): String {
        var total = 0.0
        for (id in accounts!!.keys) {
            var acc = accounts!!.get(id)!!
            total = total + (acc.get("balance") as Long).toDouble() * fxRates!!.get(acc.get("currency") as String)!!
        }
        return formatCents(Math.round(total))
    }

    fun journalLines(): List<String> = journal!!

    private fun findAccount(id: String?): Optional<HashMap<String, Any?>> {
        if (id == null) return Optional.empty()
        return Optional.ofNullable(accounts!!.get(id))
    }

    private fun isValidDay(day: String?): Boolean {
        if (day == null) return false
        try {
            var f = SimpleDateFormat("yyyy-MM-dd")
            f.isLenient = false
            f.parse(day)
            return day.length == 10
        } catch (e: Exception) {
            return false
        }
    }

    companion object {
        /** "12.5" → 1250; "12.345" → 1234 (trunca, así estaba); null o texto → excepción. */
        @JvmStatic
        fun parseCents(text: String?): Long {
            var t = text!!.trim()
            var negative = t.startsWith("-")
            if (negative) t = t.substring(1)
            var parts = t.split(".")
            var whole = parts[0].toLong()
            var frac = 0L
            if (parts.size > 1) {
                var f = (parts[1] + "00").substring(0, 2)
                frac = f.toLong()
            }
            var cents = whole * 100 + frac
            return if (negative) -cents else cents
        }

        @JvmStatic
        fun formatCents(cents: Long): String {
            var sign = if (cents < 0) "-" else ""
            var abs = Math.abs(cents)
            var frac = (abs % 100).toString()
            if (frac.length < 2) frac = "0" + frac
            return sign + (abs / 100) + "." + frac
        }
    }
}
