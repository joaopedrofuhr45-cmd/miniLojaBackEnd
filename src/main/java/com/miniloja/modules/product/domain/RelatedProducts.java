package com.miniloja.modules.product.domain;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Regras de "produto relacionado", separadas do banco pra dar pra testar sem Spring.
 * Só entra quem tem algo em comum de verdade (mesmo tipo de peça ou mesma categoria): sem parentesco, sem sugestão.
 */
public final class RelatedProducts {

    private static final Pattern ACCENTS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Pattern NOT_LETTER = Pattern.compile("[^a-z0-9]+");
    private static final Set<String> STOPWORDS = Set.of("de", "da", "do", "com", "para", "em", "e", "a", "o", "kit");

    private RelatedProducts() {
    }

    /** Tipo da peça = primeira palavra do nome, sem acento e em minúsculas ("Calça Jeans Slim" → "calca"). */
    public static String typeOf(String name) {
        List<String> tokens = tokens(name);
        return tokens.isEmpty() ? "" : tokens.get(0);
    }

    /**
     * Prefixo pro LIKE do banco: primeira palavra do nome em minúsculas, só letras, MANTENDO acento
     * (o banco compara com o nome como está gravado: "calça", não "calca"). Vazio = sem tipo.
     */
    public static String queryPrefix(String name) {
        if (name == null) {
            return "";
        }
        String first = name.trim().toLowerCase(Locale.ROOT).split("\\s+")[0];
        return first.replaceAll("[^\\p{L}\\p{N}]", "");
    }

    /**
     * Pontuação de parentesco entre {@code base} e {@code other}: mesmo tipo (+4), mesma categoria (+2)
     * e +1 por palavra a mais em comum no nome (cor, material...). 0 = não é parente.
     */
    public static int score(Product base, Product other) {
        boolean sameType = !typeOf(base.getName()).isEmpty() && typeOf(base.getName()).equals(typeOf(other.getName()));
        boolean sameCategory = base.getCategory().getId().equals(other.getCategory().getId());
        if (!sameType && !sameCategory) {
            return 0;
        }
        Set<String> shared = new HashSet<>(tokens(base.getName()));
        shared.retainAll(tokens(other.getName()));
        shared.remove(typeOf(base.getName()));
        return (sameType ? 4 : 0) + (sameCategory ? 2 : 0) + shared.size();
    }

    /** Parentes de {@code base}, do mais parecido pro menos (empate: preço mais próximo, depois id). */
    public static List<Product> rank(Product base, List<Product> candidates, int limit) {
        return candidates.stream()
                .filter(c -> !c.getId().equals(base.getId()))
                .filter(c -> score(base, c) > 0)
                .sorted(Comparator
                        .comparingInt((Product c) -> score(base, c)).reversed()
                        .thenComparing(c -> c.getPrice().subtract(base.getPrice()).abs())
                        .thenComparing(Product::getId))
                .limit(Math.max(limit, 0))
                .toList();
    }

    private static List<String> tokens(String name) {
        if (name == null) {
            return List.of();
        }
        String plain = ACCENTS.matcher(Normalizer.normalize(name.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)).replaceAll("");
        return NOT_LETTER.splitAsStream(plain)
                .filter(t -> t.length() > 1 && !STOPWORDS.contains(t))
                .toList();
    }
}
