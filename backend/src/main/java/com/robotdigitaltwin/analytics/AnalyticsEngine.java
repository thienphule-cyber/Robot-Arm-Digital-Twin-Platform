package com.robotdigitaltwin.analytics;

import com.robotdigitaltwin.model.AnalyticsReport;
import com.robotdigitaltwin.model.JointAnalytics;
import com.robotdigitaltwin.model.JointMeasurement;
import com.robotdigitaltwin.model.SimulationSession;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Computes aggregated statistics from a list of JointMeasurements.
 *
 * Produces:
 *   - JointAnalytics for each of the 6 joints
 *   - Session-level summary (max temp, max current, max velocity)
 *   - Full AnalyticsReport combining session + per-joint analytics
 */
public class AnalyticsEngine {

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Computes a full AnalyticsReport from raw measurements.
     *
     * @param session      the session being analysed
     * @param measurements all JointMeasurements for the session
     * @return             AnalyticsReport with per-joint and summary stats
     */
    public AnalyticsReport compute(SimulationSession session,
                                    List<JointMeasurement> measurements) {
        if (measurements == null || measurements.isEmpty()) {
            return emptyReport(session);
        }

        // Build per-joint accumulators
        Map<Integer, MetricAccumulator> posAcc   = new HashMap<>();
        Map<Integer, MetricAccumulator> velAcc   = new HashMap<>();
        Map<Integer, MetricAccumulator> tempAcc  = new HashMap<>();
        Map<Integer, MetricAccumulator> currAcc  = new HashMap<>();
        Map<Integer, String>            names    = new HashMap<>();

        for (JointMeasurement m : measurements) {
            int id = m.getJointId();
            posAcc .computeIfAbsent(id, k -> new MetricAccumulator()).add(m.getPositionDeg());
            velAcc .computeIfAbsent(id, k -> new MetricAccumulator()).add(Math.abs(m.getVelocityDps()));
            tempAcc.computeIfAbsent(id, k -> new MetricAccumulator()).add(m.getTemperatureC());
            currAcc.computeIfAbsent(id, k -> new MetricAccumulator()).add(m.getCurrentA());
            names  .putIfAbsent(id, m.getJointName());
        }

        // Build JointAnalytics list
        List<JointAnalytics> jointAnalyticsList = new ArrayList<>();
        for (int id : posAcc.keySet()) {
            JointAnalytics ja = new JointAnalytics(id, names.get(id));
            ja.setSampleCount(posAcc.get(id).getCount());

            ja.setMinPositionDeg(posAcc.get(id).getMin());
            ja.setMaxPositionDeg(posAcc.get(id).getMax());
            ja.setAvgPositionDeg(posAcc.get(id).getAvg());

            ja.setMinVelocityDps(velAcc.get(id).getMin());
            ja.setMaxVelocityDps(velAcc.get(id).getMax());
            ja.setAvgVelocityDps(velAcc.get(id).getAvg());

            ja.setMinTemperatureC(tempAcc.get(id).getMin());
            ja.setMaxTemperatureC(tempAcc.get(id).getMax());
            ja.setAvgTemperatureC(tempAcc.get(id).getAvg());

            ja.setMinCurrentA(currAcc.get(id).getMin());
            ja.setMaxCurrentA(currAcc.get(id).getMax());
            ja.setAvgCurrentA(currAcc.get(id).getAvg());

            jointAnalyticsList.add(ja);
        }

        jointAnalyticsList.sort((a, b) -> Integer.compare(a.getJointId(), b.getJointId()));

        // Session-level summary
        double maxTemp  = tempAcc.values().stream().mapToDouble(MetricAccumulator::getMax).max().orElse(0);
        double maxCurr  = currAcc.values().stream().mapToDouble(MetricAccumulator::getMax).max().orElse(0);
        double maxVel   = velAcc.values().stream().mapToDouble(MetricAccumulator::getMax).max().orElse(0);
        double simTimeSec = session.getDurationMs() / 1000.0;

        return new AnalyticsReport(
                session, jointAnalyticsList,
                simTimeSec, maxTemp, maxCurr, maxVel
        );
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private AnalyticsReport emptyReport(SimulationSession session) {
        return new AnalyticsReport(session, new ArrayList<>(), 0, 0, 0, 0);
    }
}