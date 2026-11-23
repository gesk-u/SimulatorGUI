package simu.model;

import simu.framework.IEventType;

public enum EventType implements IEventType {
	ARRIVAL,
	DEP_RECEPTION,
	DEP_XRAY,
	DEP_DENTIST,
	DEP_HYGIENIST;
}
