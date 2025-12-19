package com.concours.deliberation;

import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;

    public class test {
        public static void main(String[] args) throws Exception {
//            System.loadLibrary("onnxruntime"); // sans extension
            OrtEnvironment env = OrtEnvironment.getEnvironment();
            OrtSession session = env.createSession("D:\\deliberation\\models\\model.onnx", new OrtSession.SessionOptions());
            System.out.println("ONNX loaded OK");
        }
    }


