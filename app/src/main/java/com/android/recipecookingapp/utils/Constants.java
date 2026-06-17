package com.android.recipecookingapp.utils;

public class Constants {
    // Realtime Database Paths
    public static final String DB_USERS = "users";
    public static final String DB_RECIPES = "recipes";
    public static final String DB_CATEGORIES = "categories";
    public static final String DB_RATINGS = "ratings";
    public static final String DB_FAVORITES = "favorites";
    public static final String DB_HISTORIES = "histories";
    public static final String DB_FEEDBACKS = "feedbacks";

    // Intent Keys
    public static final String KEY_RECIPE_ID = "recipeId";
    public static final String KEY_CATEGORY_ID = "categoryId";
    public static final String KEY_CATEGORY_NAME = "categoryName";

    // SharedPreferences Keys
    public static final String PREF_NAME = "CookGuidePrefs";
    public static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    public static final String KEY_USER_ID = "userId";
    public static final String KEY_USER_EMAIL = "userEmail";
    public static final String KEY_USER_NAME = "userName";

    // Pagination
    public static final int BANNER_LIMIT = 5;
    public static final int POPULAR_LIMIT = 10;
    public static final int NEW_LIMIT = 8;
    public static final int HOT_WEEK_LIMIT = 6;
    public static final int HISTORY_LIMIT = 50;
    public static final long AUTO_SLIDE_DELAY = 3000L;
}
