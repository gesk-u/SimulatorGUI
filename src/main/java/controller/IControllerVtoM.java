package controller;

/* interface for the UI */
public interface IControllerVtoM {
		public void startSimulation();
		public void increaseSpeed();
		public void decreaseSpeed();
		public long getCurrentDelay();
	    public void skipToEnd();
}
