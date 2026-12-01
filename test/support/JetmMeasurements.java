package support;

import etm.core.aggregation.Aggregate;
import etm.core.configuration.BasicEtmConfigurator;
import etm.core.configuration.EtmManager;
import etm.core.monitor.EtmMonitor;
import etm.core.monitor.EtmPoint;

import java.util.Objects;
import java.util.function.Supplier;

public final class JetmMeasurements implements AutoCloseable {

    private static final int WARM_UP = 100;
    private static final int SAMPLES = 300;

    private final EtmMonitor monitor;

    public JetmMeasurements() {
        BasicEtmConfigurator.configure();
        monitor = EtmManager.getEtmMonitor();
        monitor.start();
    }

    /**
     * Prepara los datos fuera de la ventana medida. Cada invocación usa un estado apto
     * para repetir la operación, también cuando la operación modifica el tablero.
     */
    public double averageMillis(String requirement, Supplier<Runnable> prepare) {
        for (int i = 0; i < WARM_UP; i++) {
            prepare.get().run();
        }
        monitor.reset();
        for (int i = 0; i < SAMPLES; i++) {
            Runnable operation = prepare.get();
            EtmPoint point = monitor.createPoint(requirement);
            try {
                operation.run();
            } finally {
                point.collect();
            }
        }

        double[] average = new double[1];
        monitor.render(measurements -> {
            Aggregate aggregate = (Aggregate) Objects.requireNonNull(measurements.get(requirement),
                    "JETM debe registrar el punto " + requirement);
            average[0] = aggregate.getAverage();
            System.out.printf(java.util.Locale.ROOT, "%s n=%d media=%.6f ms max=%.6f ms%n",
                    requirement, aggregate.getMeasurements(), average[0], aggregate.getMax());
        });
        return average[0];
    }

    @Override
    public void close() {
        monitor.stop();
    }
}
