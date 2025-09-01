package org.astrum;

import java.text.Normalizer;

public class EntryStringGenerator {
    public static String getEntryName(AppConfig config, String dirName) {
        StringBuilder dirNameWithVersion = new StringBuilder(dirName);
        if (config.getVersion() > 1) {
            dirNameWithVersion.append(" " + config.getVersion());
        }
        String entryName = String.format("[%s] %s %s| %s - %s | (%s) | WA",
                config.getGeo(),
                config.getOfferName(),
                !config.getMark().isEmpty() ? "|" + config.getMark() : "",
                config.getSiteName(),
                dirNameWithVersion.toString().trim(),
                config.isForm() ? "Form" : "Offer");

        return entryName;
    }

    public static String getUrl(String dirName, AppConfig config) {
        String normalizedCelebName = Normalizer.normalize(dirName, Normalizer.Form.NFD);
        String noLatinScript = normalizedCelebName.replaceAll("\\p{InCombiningDiacriticalMarks}+", "").trim();
        String[] words = noLatinScript.split(" ");
        String modifiedName = words[words.length - 1];

        String url = String.format("land-%s-%s-%s-%s-%s-v%d",
                config.getOfferName().replace(" ", ""),
                config.getGeo(),
                config.getSiteName().replace(" ", ""),
                modifiedName.toString(),
                config.isForm() ? "form" : "nf",
                config.getVersion());

        return url.toLowerCase();
    }
}
