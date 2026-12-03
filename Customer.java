package kitchenpanicmainpage;
public class Customer {

    private Recipe order;
    private int patience;
    private int maxPatience;
    private boolean served;
    private boolean vip;

    public Customer(Recipe order, int patience) {
        this(order, patience, false);
    }

    public Customer(Recipe order, int patience, boolean vip) {
        this.order = order;
        this.patience = patience;
        this.maxPatience = patience;
        this.served = false;
        this.vip = vip;
    }

    // VIP guests are less patient but pay double points.
    public boolean isVip() {
        return vip;
    }

    public Recipe getOrder() {
        return order;
    }

    public int getPatience() {
        return patience;
    }

    public int getMaxPatience() {
        return maxPatience;
    }

    public boolean isServed() {
        return served;
    }

    public void setServed(boolean served) {
        this.served = served;
    }

    // Called every second by GameEngine.
    public void decreasePatience() {
        if (patience > 0 && !served) {
            patience--;
        }
    }

    public boolean isExpired() {
        return patience <= 0 && !served;
    }

    // TODO [INTEGRATION]: Use this value for the
    // customer patience ProgressBar in GameEngine.
    public double getPatienceProgress() {
        return (double) patience / maxPatience;
    }
}
