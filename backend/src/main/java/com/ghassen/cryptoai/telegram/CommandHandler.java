package com.ghassen.cryptoai.telegram;

public interface CommandHandler {
    /** Command keyword without leading slash, e.g. "buy". */
    String command();

    /** Short usage hint shown in /help. */
    String help();

    /** Handle the command. args = everything after the command keyword. */
    String handle(long chatId, String[] args);
}
