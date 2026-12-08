package com.example.domain

import com.example.model.StockAnalysis
import java.util.Locale

data class FormulaTemplate(
    val id: String,
    val name: String,
    val formula: String,
    val subtitle: String
)

sealed class FormulaParseResult {
    data class Valid(val ast: BoolExpr) : FormulaParseResult()
    data class Error(val message: String) : FormulaParseResult()
}

fun interface BoolExpr {
    fun evaluate(stock: StockAnalysis): Boolean
}

fun interface NumExpr {
    fun evaluate(stock: StockAnalysis): Double?
}

object QueryFormulaParser {

    val knownVariables: List<Pair<String, String>> = listOf(
        "Price" to "Current share price",
        "RSI" to "RSI oscillator",
        "SMA20" to "Fast SMA price",
        "SMA50" to "Medium SMA price",
        "SMA200" to "Slow SMA price",
        "MACD" to "MACD Histogram",
        "BBPctB" to "Bollinger %B",
        "StochK" to "Stochastic %K",
        "RVOL" to "Relative Volume",
        "ATR" to "ATR Volatility %",
        "Ret1M" to "1-Month Return %",
        "Ret3M" to "3-Month Return %",
        "TechScore" to "Composite Tech Score",
        "PE" to "P/E Ratio (TTM)",
        "FwdPE" to "Forward P/E",
        "PEG" to "PEG Ratio",
        "PS" to "Price / Sales",
        "PB" to "Price / Book",
        "EVEBITDA" to "EV / EBITDA",
        "ROE" to "Return on Equity %",
        "ROA" to "Return on Assets %",
        "ROCE" to "Return on Capital Employed %",
        "Margin" to "Net Profit Margin %",
        "OpMargin" to "Operating Margin %",
        "RevGrowth" to "Revenue Growth YoY %",
        "EPSGrowth" to "EPS Growth YoY %",
        "DebtEquity" to "Debt / Equity",
        "CurrentRatio" to "Current Ratio",
        "DivYield" to "Dividend Yield %",
        "FCFYield" to "Free Cash Flow Yield %",
        "EarningsYield" to "Earnings Yield % (100/PE)",
        "Beta" to "5Y Beta",
        "MktCap" to "Market Cap (\$B)",
        "Piotroski" to "Piotroski F-Score (0-9)",
        "AltmanZ" to "Altman Z-Score",
        "MarginOfSafety" to "Intrinsic Margin of Safety %"
    )

    val proTemplates: List<FormulaTemplate> = listOf(
        FormulaTemplate(
            id = "tpl_magic",
            name = "Greenblatt Magic Formula",
            formula = "ROCE > 18 AND EarningsYield > 4 AND AltmanZ > 3",
            subtitle = "High capital efficiency + strong earnings yield + fortress balance sheet"
        ),
        FormulaTemplate(
            id = "tpl_piotroski_value",
            name = "Piotroski Quality Dip",
            formula = "Piotroski >= 7 AND RSI < 50 AND PE < 30",
            subtitle = "Fundamental strength >= 7/9 pulling back at reasonable multiple"
        ),
        FormulaTemplate(
            id = "tpl_golden_trend",
            name = "Institutional Golden Cross",
            formula = "Price > SMA50 AND SMA50 > SMA200 AND MACD > 0 AND RVOL > 0.9",
            subtitle = "Direct moving-average alignment with positive MACD momentum"
        ),
        FormulaTemplate(
            id = "tpl_intrinsic_garp",
            name = "Undervalued Compounders",
            formula = "MarginOfSafety > 5 AND RevGrowth > 10 AND (PE / RevGrowth) < 2.2",
            subtitle = "Trading below estimated fair value with growth-adjusted discount"
        ),
        FormulaTemplate(
            id = "tpl_fortress_income",
            name = "Fortress Dividend Yield",
            formula = "DivYield > 2 AND DebtEquity < 1.5 AND AltmanZ > 2.5 AND FCFYield > 3.5",
            subtitle = "Well-covered dividends backed by free cash flow and low distress risk"
        )
    )

    fun parse(input: String): FormulaParseResult {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) {
            return FormulaParseResult.Error("Enter a formula expression.")
        }
        return try {
            val tokens = tokenize(trimmed)
            val parser = Parser(tokens)
            val expr = parser.parseOr()
            if (!parser.isAtEnd()) {
                return FormulaParseResult.Error("Unexpected token '${parser.peek().raw}'")
            }
            FormulaParseResult.Valid(expr)
        } catch (e: ParseException) {
            FormulaParseResult.Error(e.message ?: "Invalid formula syntax")
        }
    }

    private fun resolveVariable(name: String, stock: StockAnalysis): Double? {
        return when (name.lowercase(Locale.US)) {
            "price", "close" -> stock.price
            "rsi" -> stock.technicals.rsi
            "sma20", "smafast" -> stock.technicals.smaFast
            "sma50", "smamedium" -> stock.technicals.smaMedium
            "sma200", "smaslow" -> stock.technicals.smaSlow
            "macd", "macdhist" -> stock.technicals.macdHistogram
            "bbpctb", "bb" -> stock.technicals.bollingerPercentB
            "stochk", "stoch" -> stock.technicals.stochasticK
            "rvol" -> stock.technicals.relativeVolume
            "atr" -> stock.technicals.atrPercent
            "ret1m" -> stock.technicals.return1MPct
            "ret3m" -> stock.technicals.return3MPct
            "ret6m" -> stock.technicals.return6MPct
            "techscore", "score" -> stock.technicals.compositeScore.toDouble()
            "pe", "peratio" -> stock.peRatio
            "fwdpe", "forwardpe" -> stock.forwardPe
            "peg" -> stock.pegRatio
            "ps" -> stock.priceToSales
            "pb" -> stock.priceToBook
            "evebitda" -> stock.evToEbitda
            "eps" -> stock.eps
            "roe" -> stock.roePct
            "roa" -> stock.roaPct
            "roce" -> stock.quality.rocePct
            "margin", "netmargin", "profitmargin" -> stock.profitMarginPct
            "opmargin" -> stock.operatingMarginPct
            "revgrowth" -> stock.revenueGrowthPct
            "epsgrowth" -> stock.epsGrowthPct
            "debtequity", "de" -> stock.debtToEquity
            "currentratio", "cr" -> stock.currentRatio
            "divyield", "dividend" -> stock.dividendYieldPct
            "fcfyield", "fcf" -> stock.fcfYieldPct
            "earningsyield", "ey" -> stock.quality.earningsYieldPct
            "beta" -> stock.beta
            "mktcap", "marketcap" -> stock.marketCapBillions
            "piotroski", "fscore" -> stock.quality.piotroskiScore?.toDouble()
            "altmanz", "zscore" -> stock.quality.altmanZScore
            "intrinsic", "fairvalue" -> stock.quality.intrinsicValue
            "marginofsafety", "mos" -> stock.quality.marginOfSafetyPct
            "change", "chg" -> stock.changePercent
            else -> null
        }
    }

    private val validVarKeys: Set<String> = setOf(
        "price", "close", "rsi", "sma20", "smafast", "sma50", "smamedium", "sma200", "smaslow",
        "macd", "macdhist", "bbpctb", "bb", "stochk", "stoch", "rvol", "atr", "ret1m", "ret3m",
        "ret6m", "techscore", "score", "pe", "peratio", "fwdpe", "forwardpe", "peg", "ps", "pb",
        "evebitda", "eps", "roe", "roa", "roce", "margin", "netmargin", "profitmargin", "opmargin",
        "revgrowth", "epsgrowth", "debtequity", "de", "currentratio", "cr", "divyield", "dividend",
        "fcfyield", "fcf", "earningsyield", "ey", "beta", "mktcap", "marketcap", "piotroski",
        "fscore", "altmanz", "zscore", "intrinsic", "fairvalue", "marginofsafety", "mos", "change", "chg"
    )

    private enum class TokType {
        NUMBER, IDENT, AND, OR, NOT,
        GT, GTE, LT, LTE, EQ, NEQ,
        PLUS, MINUS, STAR, SLASH,
        LPAREN, RPAREN, EOF
    }

    private data class Token(val type: TokType, val raw: String)

    private class ParseException(msg: String) : RuntimeException(msg)

    private fun tokenize(src: String): List<Token> {
        val out = mutableListOf<Token>()
        var i = 0
        while (i < src.length) {
            val ch = src[i]
            when {
                ch.isWhitespace() -> i++
                ch == '(' -> { out.add(Token(TokType.LPAREN, "(")); i++ }
                ch == ')' -> { out.add(Token(TokType.RPAREN, ")")); i++ }
                ch == '+' -> { out.add(Token(TokType.PLUS, "+")); i++ }
                ch == '-' -> { out.add(Token(TokType.MINUS, "-")); i++ }
                ch == '*' -> { out.add(Token(TokType.STAR, "*")); i++ }
                ch == '/' -> { out.add(Token(TokType.SLASH, "/")); i++ }
                ch == '>' -> {
                    if (i + 1 < src.length && src[i + 1] == '=') {
                        out.add(Token(TokType.GTE, ">=")); i += 2
                    } else {
                        out.add(Token(TokType.GT, ">")); i++
                    }
                }
                ch == '<' -> {
                    if (i + 1 < src.length && src[i + 1] == '=') {
                        out.add(Token(TokType.LTE, "<=")); i += 2
                    } else {
                        out.add(Token(TokType.LT, "<")); i++
                    }
                }
                ch == '=' -> {
                    if (i + 1 < src.length && src[i + 1] == '=') {
                        out.add(Token(TokType.EQ, "==")); i += 2
                    } else {
                        out.add(Token(TokType.EQ, "=")); i++
                    }
                }
                ch == '!' && i + 1 < src.length && src[i + 1] == '=' -> {
                    out.add(Token(TokType.NEQ, "!=")); i += 2
                }
                ch == '&' && i + 1 < src.length && src[i + 1] == '&' -> {
                    out.add(Token(TokType.AND, "&&")); i += 2
                }
                ch == '|' && i + 1 < src.length && src[i + 1] == '|' -> {
                    out.add(Token(TokType.OR, "||")); i += 2
                }
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var seenDot = (ch == '.')
                    i++
                    while (i < src.length && (src[i].isDigit() || (!seenDot && src[i] == '.'))) {
                        if (src[i] == '.') seenDot = true
                        i++
                    }
                    out.add(Token(TokType.NUMBER, src.substring(start, i)))
                }
                ch.isLetter() || ch == '_' -> {
                    val start = i
                    i++
                    while (i < src.length && (src[i].isLetterOrDigit() || src[i] == '_')) {
                        i++
                    }
                    val word = src.substring(start, i)
                    when (word.uppercase(Locale.US)) {
                        "AND" -> out.add(Token(TokType.AND, word))
                        "OR" -> out.add(Token(TokType.OR, word))
                        "NOT" -> out.add(Token(TokType.NOT, word))
                        else -> out.add(Token(TokType.IDENT, word))
                    }
                }
                else -> throw ParseException("Unexpected character '$ch'")
            }
        }
        out.add(Token(TokType.EOF, ""))
        return out
    }

    private class Parser(private val tokens: List<Token>) {
        private var pos = 0

        fun peek(): Token = tokens[pos]
        fun isAtEnd(): Boolean = peek().type == TokType.EOF

        private fun advance(): Token = tokens[pos++]
        private fun match(vararg types: TokType): Boolean {
            if (peek().type in types) {
                advance()
                return true
            }
            return false
        }

        fun parseOr(): BoolExpr {
            var left = parseAnd()
            while (match(TokType.OR)) {
                val right = parseAnd()
                val l = left
                left = object : BoolExpr {
                    override fun evaluate(stock: StockAnalysis) = l.evaluate(stock) || right.evaluate(stock)
                }
            }
            return left
        }

        private fun parseAnd(): BoolExpr {
            var left = parseUnaryBool()
            while (match(TokType.AND)) {
                val right = parseUnaryBool()
                val l = left
                left = object : BoolExpr {
                    override fun evaluate(stock: StockAnalysis) = l.evaluate(stock) && right.evaluate(stock)
                }
            }
            return left
        }

        private fun parseUnaryBool(): BoolExpr {
            if (match(TokType.NOT)) {
                val inner = parseUnaryBool()
                return object : BoolExpr {
                    override fun evaluate(stock: StockAnalysis) = !inner.evaluate(stock)
                }
            }
            // Lookahead to distinguish parenthesized boolean expression from parenthesized arithmetic comparison
            if (peek().type == TokType.LPAREN) {
                val savedPos = pos
                try {
                    advance()
                    val innerBool = parseOr()
                    if (match(TokType.RPAREN)) {
                        val nextType = peek().type
                        if (nextType in setOf(TokType.EOF, TokType.AND, TokType.OR, TokType.RPAREN)) {
                            return innerBool
                        }
                    }
                } catch (_: ParseException) {
                    // Fall back to arithmetic comparison
                }
                pos = savedPos
            }
            return parseComparison()
        }

        private fun parseComparison(): BoolExpr {
            val left = parseAddSub()
            val op = peek()
            if (op.type !in setOf(TokType.GT, TokType.GTE, TokType.LT, TokType.LTE, TokType.EQ, TokType.NEQ)) {
                throw ParseException("Expected comparison operator (>, <, >=, <=, =) after expression")
            }
            advance()
            val right = parseAddSub()
            return object : BoolExpr {
                override fun evaluate(stock: StockAnalysis): Boolean {
                    val lv = left.evaluate(stock) ?: return false
                    val rv = right.evaluate(stock) ?: return false
                    if (lv.isNaN() || rv.isNaN() || lv.isInfinite() || rv.isInfinite()) return false
                    return when (op.type) {
                        TokType.GT -> lv > rv
                        TokType.GTE -> lv >= rv
                        TokType.LT -> lv < rv
                        TokType.LTE -> lv <= rv
                        TokType.EQ -> kotlin.math.abs(lv - rv) < 1e-6
                        TokType.NEQ -> kotlin.math.abs(lv - rv) >= 1e-6
                        else -> false
                    }
                }
            }
        }

        private fun parseAddSub(): NumExpr {
            var left = parseMulDiv()
            while (peek().type == TokType.PLUS || peek().type == TokType.MINUS) {
                val op = advance().type
                val right = parseMulDiv()
                val l = left
                left = object : NumExpr {
                    override fun evaluate(stock: StockAnalysis): Double? {
                        val a = l.evaluate(stock) ?: return null
                        val b = right.evaluate(stock) ?: return null
                        return if (op == TokType.PLUS) a + b else a - b
                    }
                }
            }
            return left
        }

        private fun parseMulDiv(): NumExpr {
            var left = parseUnaryNum()
            while (peek().type == TokType.STAR || peek().type == TokType.SLASH) {
                val op = advance().type
                val right = parseUnaryNum()
                val l = left
                left = object : NumExpr {
                    override fun evaluate(stock: StockAnalysis): Double? {
                        val a = l.evaluate(stock) ?: return null
                        val b = right.evaluate(stock) ?: return null
                        if (op == TokType.SLASH) {
                            return if (kotlin.math.abs(b) < 1e-9) null else a / b
                        }
                        return a * b
                    }
                }
            }
            return left
        }

        private fun parseUnaryNum(): NumExpr {
            if (match(TokType.MINUS)) {
                val inner = parseUnaryNum()
                return object : NumExpr {
                    override fun evaluate(stock: StockAnalysis): Double? = inner.evaluate(stock)?.let { -it }
                }
            }
            if (match(TokType.PLUS)) return parseUnaryNum()
            return parsePrimaryNum()
        }

        private fun parsePrimaryNum(): NumExpr {
            val tok = peek()
            return when (tok.type) {
                TokType.NUMBER -> {
                    advance()
                    val num = tok.raw.toDoubleOrNull()
                        ?: throw ParseException("Invalid number '${tok.raw}'")
                    object : NumExpr {
                        override fun evaluate(stock: StockAnalysis): Double = num
                    }
                }
                TokType.IDENT -> {
                    advance()
                    if (tok.raw.lowercase(Locale.US) !in validVarKeys) {
                        throw ParseException("Unknown metric '${tok.raw}'. Tap a variable chip below.")
                    }
                    object : NumExpr {
                        override fun evaluate(stock: StockAnalysis): Double? = resolveVariable(tok.raw, stock)
                    }
                }
                TokType.LPAREN -> {
                    advance()
                    val expr = parseAddSub()
                    if (!match(TokType.RPAREN)) {
                        throw ParseException("Missing closing ')'")
                    }
                    expr
                }
                else -> throw ParseException("Expected metric or number, found '${tok.raw.ifEmpty { "end of query" }}'")
            }
        }
    }
}
