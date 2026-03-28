package duongvip.app.recipecookingapp.model;

public class Step {
    private int order;
    private String description;

    public Step() {}

    public Step(int order, String description) {
        this.order = order;
        this.description = description;
    }

    public int getOrder() { return order; }
    public void setOrder(int order) { this.order = order; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
