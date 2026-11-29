package br.unb.estudio.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public final class ConnectionFactory {
    private static final Map<String, String> DOTENV = carregarDotEnv();

    private ConnectionFactory() {
    }

    public static void validarConfiguracao() {
        obterObrigatoria("DB_URL");
        obterObrigatoria("DB_USER");
        if (!usarPgPass()) {
            obterObrigatoria("DB_PASS");
        }
    }

    public static Connection getConnection() throws SQLException {
        String url = obterObrigatoria("DB_URL");
        String user = obterObrigatoria("DB_USER");

        Properties props = new Properties();
        props.setProperty("user", user);

        if (!usarPgPass()) {
            props.setProperty("password", obterObrigatoria("DB_PASS"));
        }

        return DriverManager.getConnection(url, props);
    }

    private static boolean usarPgPass() {
        return "true".equalsIgnoreCase(obterOpcional("DB_USE_PGPASS"));
    }

    private static String obterObrigatoria(String chave) {
        String valor = obterOpcional(chave);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException(
                    "Variável de configuração obrigatória ausente: " + chave
                            + ". Defina-a nas variáveis de ambiente do sistema ou no arquivo local .env (ignorado pelo Git).");
        }
        return valor;
    }

    private static String obterOpcional(String chave) {
        String valorEnv = System.getenv(chave);
        if (valorEnv != null && !valorEnv.isBlank()) {
            return valorEnv.trim();
        }
        return DOTENV.get(chave);
    }

    private static Map<String, String> carregarDotEnv() {
        Path caminho = Path.of(".env");
        if (!Files.exists(caminho)) {
            return Collections.emptyMap();
        }

        Map<String, String> mapa = new HashMap<>();
        try {
            for (String linha : Files.readAllLines(caminho, StandardCharsets.UTF_8)) {
                String limpa = linha.replace("\uFEFF", "").trim();
                if (limpa.isEmpty() || limpa.startsWith("#")) {
                    continue;
                }
                int idx = limpa.indexOf('=');
                if (idx <= 0) {
                    continue;
                }
                String chave = limpa.substring(0, idx).trim();
                String valor = limpa.substring(idx + 1).trim();
                if ((valor.startsWith("\"") && valor.endsWith("\"") && valor.length() >= 2)
                        || (valor.startsWith("'") && valor.endsWith("'") && valor.length() >= 2)) {
                    valor = valor.substring(1, valor.length() - 1);
                }
                mapa.put(chave, valor);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível ler o arquivo .env local.", e);
        }
        return Collections.unmodifiableMap(mapa);
    }
}