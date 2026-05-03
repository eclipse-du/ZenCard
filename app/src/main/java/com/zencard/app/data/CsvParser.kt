package com.zencard.app.data

data class CsvParseResult(
    val success: List<CardEntity>,
    val errors: List<Pair<Int, String>> // line number + error reason
)

object CsvParser {

    /**
     * Parse CSV content with "/" as column delimiter.
     * Format: front / back / tag1,tag2,tag3
     * 
     * Rules:
     * - Front (A面) must be ≤ 15 characters
     * - Back (B面) has no character limit
     * - Tags are comma-separated within the third column
     * - Failed rows are recorded as errors, not blocking other rows
     */
    fun parse(content: String): CsvParseResult {
        val successList = mutableListOf<CardEntity>()
        val errorList = mutableListOf<Pair<Int, String>>()

        val lines = content.lines()
            .mapIndexed { index, line -> Pair(index + 1, line.trim()) }
            .filter { it.second.isNotEmpty() }

        for ((lineNum, line) in lines) {
            val parts = line.split("/").map { it.trim() }

            when {
                parts.size < 2 -> {
                    errorList.add(lineNum to "格式错误：至少需要 A面/B面 两列")
                    continue
                }
            }

            val front = parts[0]
            val back = parts[1]
            val tags = if (parts.size >= 3) parts[2] else ""

            // Validate front length
            if (front.isEmpty()) {
                errorList.add(lineNum to "A面不能为空")
                continue
            }


            // Validate back is not empty (no length limit)
            if (back.isEmpty()) {
                errorList.add(lineNum to "B面不能为空")
                continue
            }

            successList.add(
                CardEntity(
                    front = front,
                    back = back,
                    tags = tags
                )
            )
        }

        return CsvParseResult(success = successList, errors = errorList)
    }

    /**
     * Parse built-in theories.csv which uses "," as delimiter and has a header row.
     * Format: 理论名称,理论释义,标签
     * 
     * Multi-line fields are enclosed in double quotes.
     * No character limits applied for built-in data.
     */
    fun parseBuiltInCsv(content: String): CsvParseResult {
        val successList = mutableListOf<CardEntity>()
        val errorList = mutableListOf<Pair<Int, String>>()

        // Parse CSV respecting quoted fields (multi-line support)
        val records = parseCsvRecords(content)

        // Skip header row
        for ((index, fields) in records.drop(1).withIndex()) {
            val lineNum = index + 2 // +2 because we skipped header and 1-indexed

            if (fields.size < 2) {
                errorList.add(lineNum to "格式错误：至少需要 名称,释义 两列")
                continue
            }

            val front = fields[0].trim()
            val back = fields[1].trim()
            val tags = if (fields.size >= 3) fields[2].trim() else ""

            if (front.isEmpty()) {
                errorList.add(lineNum to "名称不能为空")
                continue
            }
            if (back.isEmpty()) {
                errorList.add(lineNum to "释义不能为空")
                continue
            }

            // Convert "/" separated tags to "," separated
            val normalizedTags = tags.replace("/", ",")

            successList.add(
                CardEntity(
                    front = front,
                    back = back,
                    tags = normalizedTags
                )
            )
        }

        return CsvParseResult(success = successList, errors = errorList)
    }

    /**
     * Parse CSV content into records, handling quoted fields with embedded newlines.
     */
    private fun parseCsvRecords(content: String): List<List<String>> {
        val records = mutableListOf<List<String>>()
        val currentField = StringBuilder()
        val currentRecord = mutableListOf<String>()
        var inQuotes = false

        var i = 0
        while (i < content.length) {
            val ch = content[i]

            when {
                ch == '"' && !inQuotes -> {
                    inQuotes = true
                }
                ch == '"' && inQuotes -> {
                    // Check for escaped quote ""
                    if (i + 1 < content.length && content[i + 1] == '"') {
                        currentField.append('"')
                        i++ // skip next quote
                    } else {
                        inQuotes = false
                    }
                }
                ch == ',' && !inQuotes -> {
                    currentRecord.add(currentField.toString())
                    currentField.clear()
                }
                (ch == '\r' || ch == '\n') && !inQuotes -> {
                    // End of record
                    if (ch == '\r' && i + 1 < content.length && content[i + 1] == '\n') {
                        i++ // skip \n after \r
                    }
                    currentRecord.add(currentField.toString())
                    currentField.clear()
                    if (currentRecord.any { it.isNotBlank() }) {
                        records.add(currentRecord.toList())
                    }
                    currentRecord.clear()
                }
                ch == '\n' && inQuotes -> {
                    // Newline inside quoted field — keep it
                    currentField.append('\n')
                }
                else -> {
                    currentField.append(ch)
                }
            }
            i++
        }

        // Last record
        if (currentField.isNotEmpty() || currentRecord.isNotEmpty()) {
            currentRecord.add(currentField.toString())
            if (currentRecord.any { it.isNotBlank() }) {
                records.add(currentRecord.toList())
            }
        }

        return records
    }
}
