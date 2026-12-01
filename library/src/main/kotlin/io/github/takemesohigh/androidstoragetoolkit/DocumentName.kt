package io.github.takemesohigh.androidstoragetoolkit

object DocumentName {
    fun validate(name: String): String {
        require(name.isNotEmpty()) { "Document name must not be empty" }
        require(name.length <= 255) { "Document name must not exceed 255 characters" }
        require(!name.contains('/') && !name.contains('\u0000')) {
            "Document name must not contain a slash or NUL character"
        }
        require(name != "." && name != "..") {
            "Document name must not be . or .."
        }
        return name
    }
}
