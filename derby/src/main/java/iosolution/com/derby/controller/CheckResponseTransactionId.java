package iosolution.com.derby.controller;

public class CheckResponseTransactionId {

    private boolean exists;

    public CheckResponseTransactionId(boolean exists) {
        this.exists = exists;
    }

    public boolean isExists() {
        return exists;
    }

    public void setExists(boolean exists) {
        this.exists = exists;
    }

}
