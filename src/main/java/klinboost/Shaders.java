package klinboost;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Shaders {
	/** A global constant array of 16 or more numbers, e.g. "const uint TABLE[128] = ...". */
	private static final Pattern BIG_CONST_ARRAY = Pattern.compile("(?m)^const(\\s+(?:u?int|float|[iu]?vec[234])\\s+\\w+\\s*\\[\\s*(\\d+)\\s*\\]\\s*=)");

	private Shaders() {
	}

	public static String fix(String source) {
		Matcher m = BIG_CONST_ARRAY.matcher(source);
		return m.replaceAll(r -> Integer.parseInt(r.group(2)) >= 16 ? r.group(1).stripLeading() : r.group(0));
	}
}
