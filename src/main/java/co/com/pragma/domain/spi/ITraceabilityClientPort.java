package co.com.pragma.domain.spi;

import co.com.pragma.domain.model.TraceabilitySummaryModel;

public interface ITraceabilityClientPort {
    void saveTrace(TraceabilitySummaryModel trace);
}
