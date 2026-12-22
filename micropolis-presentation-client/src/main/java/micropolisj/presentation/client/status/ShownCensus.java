package micropolisj.presentation.client.status;

import java.util.Locale;
import org.jspecify.annotations.Nullable;

/** The census the status bar showed last, and the locale it was written for. */
record ShownCensus(int cityTime, int population, @Nullable Locale locale) {}
