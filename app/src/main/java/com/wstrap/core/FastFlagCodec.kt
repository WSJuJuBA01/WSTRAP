
package com.wstrap.core

import org.json.JSONObject
import java.math.BigDecimal

data class FastFlagImportResult(
    val flags: Map<String, Any>,
    val skipped: List<String>
)

object FastFlagCodec {

    const val MAX_JSON_BYTES = 1024 * 1024
    const val MAX_FLAGS = 5000

    private val keyRegex =
        Regex("^[A-Za-z][A-Za-z0-9_]{0,127}$")

    fun parse(source: String): FastFlagImportResult {
        require(source.toByteArray(Charsets.UTF_8).size <= MAX_JSON_BYTES) {
            "JSON превышает 1 МБ"
        }

        val clean = source.removePrefix("\uFEFF").trim()

        val root = try {
            JSONObject(clean)
        } catch (e: Exception) {
            throw IllegalArgumentException(
                "Ошибка JSON: ${e.message}"
            )
        }

        require(root.length() > 0) {
            "JSON не содержит флагов"
        }

        val flags = linkedMapOf<String, Any>()
        val skipped = mutableListOf<String>()

        val keys = mutableListOf<String>()
        val iterator = root.keys()

        while (iterator.hasNext()) {
            keys += iterator.next()
        }

        require(keys.size <= MAX_FLAGS) {
            "Превышено количество флагов: максимум $MAX_FLAGS"
        }

        for (key in keys) {
            if (!keyRegex.matches(key)) {
                skipped += "$key: неправильное имя"
                continue
            }

            try {
                val raw = root.opt(key)
                flags[key] = normalize(key, raw)
            } catch (e: Exception) {
                skipped += "$key: ${e.message}"
            }
        }

        if (flags.isEmpty()) {
            throw IllegalArgumentException(
                "Не удалось импортировать ни одного флага"
            )
        }

        return FastFlagImportResult(flags, skipped)
    }

    private fun normalize(key: String, raw: Any?): Any {
        require(raw != null && raw !== JSONObject.NULL) {
            "null не поддерживается"
        }

        return when {
            key.startsWith("FFlag") ||
                key.startsWith("DFFlag") -> parseBoolean(raw)

            key.startsWith("FInt") ||
                key.startsWith("DFInt") ||
                key.startsWith("FLog") ||
                key.startsWith("DFLog") -> parseInteger(raw)

            key.startsWith("FString") ||
                key.startsWith("DFString") -> {
                require(raw is String) {
                    "Ожидалась строка"
                }
                raw
            }

            else -> when (raw) {
                is String -> raw
                is Boolean -> raw

                is Number -> {
                    require(raw.toDouble().isFinite()) {
                        "Некорректное число"
                    }
                    raw
                }

                else -> throw IllegalArgumentException(
                    "Объекты и массивы не поддерживаются"
                )
            }
        }
    }

    private fun parseBoolean(raw: Any): Boolean {
        return when (raw) {
            is Boolean -> raw

            is String -> when (raw.trim().lowercase()) {
                "true" -> true
                "false" -> false
                else -> throw IllegalArgumentException(
                    "Ожидалось True или False"
                )
            }

            else -> throw IllegalArgumentException(
                "Ожидалось логическое значение"
            )
        }
    }

    private fun parseInteger(raw: Any): Number {
        val text = when (raw) {
            is Number -> raw.toString()
            is String -> raw.trim()

            else -> throw IllegalArgumentException(
                "Ожидалось целое число"
            )
        }

        val value = try {
            BigDecimal(text).longValueExact()
        } catch (_: Exception) {
            throw IllegalArgumentException(
                "Некорректное целое число"
            )
        }

        return if (value in Int.MIN_VALUE..Int.MAX_VALUE) {
            value.toInt()
        } else {
            value
        }
    }

    fun toJson(flags: Map<String, Any>): String {
        val json = JSONObject()

        flags.toSortedMap().forEach { (key, value) ->
            json.put(key, value)
        }

        return json.toString(2)
    }

    fun fromStored(source: String): Map<String, Any> {
        if (source.isBlank()) return emptyMap()

        return try {
            parse(source).flags
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun equivalent(
        first: Map<String, Any>,
        second: Map<String, Any>
    ): Boolean {
        if (first.keys != second.keys) return false

        return first.all { (key, left) ->
            val right = second[key] ?: return@all false

            if (left is Number && right is Number) {
                try {
                    BigDecimal(left.toString())
                        .compareTo(BigDecimal(right.toString())) == 0
                } catch (_: Exception) {
                    false
                }
            } else {
                left == right
            }
        }
    }
}
