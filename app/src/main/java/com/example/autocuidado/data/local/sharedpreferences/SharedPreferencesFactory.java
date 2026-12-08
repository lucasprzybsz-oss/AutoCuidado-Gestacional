package com.example.autocuidado.data.local.sharedpreferences;

import android.content.Context;
import android.content.SharedPreferences;

public final class SharedPreferencesFactory {

    private SharedPreferencesFactory() {}

    public static SharedPreferences create(Context context, String nomeArquivo) {
        return context.getSharedPreferences(nomeArquivo, Context.MODE_PRIVATE);
    }

    public static void gravar(
            SharedPreferences preferences, String chave, String valorSerializado
    ) {
        preferences.edit().putString(chave, valorSerializado).apply();
    }
}
