package duongvip.app.recipecookingapp.model;

public class Rating {
    private String id;
    private String userId;
    private String recipeId;
    private String recipeName;
    private int starCount;
    private String comment;
    private long createdAt;

    public Rating() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getRecipeId() { return recipeId; }
    public void setRecipeId(String recipeId) { this.recipeId = recipeId; }
    public String getRecipeName() { return recipeName; }
    public void setRecipeName(String recipeName) { this.recipeName = recipeName; }
    public int getStarCount() { return starCount; }
    public void setStarCount(int starCount) { this.starCount = starCount; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
