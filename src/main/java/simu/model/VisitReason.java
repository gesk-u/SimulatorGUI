package simu.model;
import static simu.model.ServicePointType.*;

public enum VisitReason {
    TOOTH_PAIN, CLEANING, CHECKUP;

    public ServicePointType[] getRoute() {
        switch (this) {
            case TOOTH_PAIN: return new ServicePointType[]{RECEPTION, XRAY, DENTIST, RECEPTION};
            case CLEANING:   return new ServicePointType[]{RECEPTION, HYGIENIST, RECEPTION};
            default:         return new ServicePointType[]{RECEPTION, DENTIST, RECEPTION}; // CHECKUP
        }
    }
}
