package io.github.colonelpanic8.freefall.auth

/** A signed-in account, either ChatGPT OAuth or a custom Skydive-compatible provider. */
interface Account {
    val description: String

    val label: String
}
