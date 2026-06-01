package com.riderbrackets

import com.intellij.openapi.editor.Editor
import com.intellij.openapi.fileEditor.FileDocumentManager
import java.util.Locale

internal data class LanguageProfile(
    val lineCommentPrefixes: List<String>,
    val blockCommentPairs: List<BlockCommentPair>,
    val openingBrackets: Set<Char>,
    val closingBrackets: Set<Char>,
    val tripleQuotedStrings: Boolean,
    val backtickStrings: Boolean,
) {
    companion object {
        fun forEditor(editor: Editor): LanguageProfile {
            val file = FileDocumentManager.getInstance().getFile(editor.document)
            val extension = file?.extension?.lowercase(Locale.ROOT).orEmpty()
            val name = file?.name?.lowercase(Locale.ROOT).orEmpty()

            return when (extension) {
                "py", "pyw", "ipynb" -> hashStyle(tripleQuotedStrings = true)
                "rb", "rake", "gemspec", "sh", "bash", "zsh", "fish", "ps1", "psm1", "yaml", "yml", "toml" -> hashStyle()
                "sql" -> cLike(lineComments = listOf("--"), backtickStrings = false)
                "html", "htm", "xml", "xhtml", "svg", "vue", "svelte" -> markup()
                "php" -> cLike(lineComments = listOf("//", "#"))
                "jsx", "tsx", "js", "ts", "mjs", "cjs" -> cLike(backtickStrings = true)
                "json", "jsonc" -> cLike(lineComments = if (extension == "jsonc") listOf("//") else emptyList())
                else -> when {
                    name == "dockerfile" || name.endsWith(".dockerfile") -> hashStyle()
                    else -> cLike(backtickStrings = true)
                }
            }
        }

        private fun cLike(
            lineComments: List<String> = listOf("//"),
            backtickStrings: Boolean = false,
        ) = LanguageProfile(
            lineCommentPrefixes = lineComments,
            blockCommentPairs = listOf(BlockCommentPair("/*", "*/")),
            openingBrackets = setOf('(', '[', '{'),
            closingBrackets = setOf(')', ']', '}'),
            tripleQuotedStrings = false,
            backtickStrings = backtickStrings,
        )

        private fun hashStyle(tripleQuotedStrings: Boolean = false) = LanguageProfile(
            lineCommentPrefixes = listOf("#"),
            blockCommentPairs = emptyList(),
            openingBrackets = setOf('(', '[', '{'),
            closingBrackets = setOf(')', ']', '}'),
            tripleQuotedStrings = tripleQuotedStrings,
            backtickStrings = true,
        )

        private fun markup() = LanguageProfile(
            lineCommentPrefixes = emptyList(),
            blockCommentPairs = listOf(BlockCommentPair("<!--", "-->")),
            openingBrackets = setOf('(', '[', '{', '<'),
            closingBrackets = setOf(')', ']', '}', '>'),
            tripleQuotedStrings = false,
            backtickStrings = true,
        )
    }
}

internal data class BlockCommentPair(
    val start: String,
    val end: String,
)
