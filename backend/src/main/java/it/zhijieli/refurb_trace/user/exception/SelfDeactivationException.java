package it.zhijieli.refurb_trace.user.exception;

public class SelfDeactivationException extends RuntimeException{
    public SelfDeactivationException() {
        super("You cannot deactivate your own account");
    }
}
