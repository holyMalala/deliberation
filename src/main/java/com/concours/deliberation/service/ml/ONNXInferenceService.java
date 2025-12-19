package com.concours.deliberation.service.ml;

import ai.onnxruntime.*;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.FloatBuffer;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;


@Slf4j
@Service
public class ONNXInferenceService implements AutoCloseable {

    private final ReentrantLock lock = new ReentrantLock();
    @Getter
    private OrtEnvironment env;
    private OrtSession session;
    private String currentModelPath;

    public ONNXInferenceService() {
        this.env = OrtEnvironment.getEnvironment();
    }

    public void loadModel(String modelPath) throws OrtException {
        lock.lock();
        try {
            if (modelPath == null || modelPath.isBlank()) {
                throw new IllegalArgumentException("modelPath null/blank");
            }
            File f = new File(modelPath);
            if (!f.exists()) {
                throw new IllegalArgumentException("ONNX model file not found: " + modelPath);
            }

            if (modelPath.equals(currentModelPath) && session != null) {
                log.info("ONNX model already loaded: {}", modelPath);
                return;
            }

            if (session != null) {
                try {
                    session.close();
                } catch (Exception ex) {
                    log.warn("Error closing previous ONNX session", ex);
                }
                session = null;
                currentModelPath = null;
            }

            OrtSession.SessionOptions options = new OrtSession.SessionOptions();
            this.session = env.createSession(modelPath, options);
            this.currentModelPath = modelPath;
            log.info("Loaded ONNX model: {}", modelPath);
        } finally {
            lock.unlock();
        }
    }

    public double predict(float[] features) throws OrtException {
        if (session == null) {
            throw new IllegalStateException("No ONNX model loaded");
        }
        long[] shape = new long[]{1, features.length};
        try (OnnxTensor tensor = OnnxTensor.createTensor(env, FloatBuffer.wrap(features), shape)) {
            Map<String, OnnxTensor> inputs = new HashMap<>();
            String inputName = session.getInputNames().iterator().next();
            inputs.put(inputName, tensor);
            try (OrtSession.Result res = session.run(inputs)) {
                Object out = res.get(0).getValue();
                if (out instanceof float[][]) {
                    float[][] arr = (float[][]) out;
                    return arr.length > 0 && arr[0].length > 0 ? arr[0][0] : 0.0;
                }
                if (out instanceof float[]) {
                    float[] arr = (float[]) out;
                    return arr.length > 0 ? arr[0] : 0.0;
                }
                if (out instanceof double[][]) {
                    double[][] darr = (double[][]) out;
                    return darr.length > 0 && darr[0].length > 0 ? darr[0][0] : 0.0;
                }
                if (out instanceof double[]) {
                    double[] darr = (double[]) out;
                    return darr.length > 0 ? darr[0] : 0.0;
                }
                log.warn("Unrecognized ONNX output type: {}", out.getClass().getName());
                try { return Double.parseDouble(out.toString()); } catch (Exception ex) { return 0.0; }
            }
        }
    }

    @Override
    public void close() {
        lock.lock();
        try {
            if (session != null) {
                try { session.close(); } catch (Exception e) { log.warn("close session err", e); }
                session = null;
            }
            if (env != null) {
                try { env.close(); } catch (Exception e) { log.warn("close env err", e); }
                env = null;
            }
        } finally {
            lock.unlock();
        }
    }

    public String getCurrentModelPath() {
        return currentModelPath;
    }
}
