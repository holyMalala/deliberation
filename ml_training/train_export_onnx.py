import pandas as pd
import numpy as np
from sklearn.ensemble import RandomForestRegressor
from sklearn.metrics import mean_squared_error
from skl2onnx import convert_sklearn
from skl2onnx.common.data_types import FloatTensorType
import json

#Charger les données
df = pd.read_csv("training_dataset.csv")

X = df.drop(columns=["label_score"])
y = df["label_score"]

#Entraîner le modèle
model = RandomForestRegressor(
    n_estimators=100,
    random_state=42
)
model.fit(X, y)

#Évaluer
preds = model.predict(X)
rmse = np.sqrt(mean_squared_error(y, preds))
print("RMSE =", rmse)

#Exporter ONNX
initial_type = [("float_input", FloatTensorType([None, X.shape[1]]))]
onnx_model = convert_sklearn(model, initial_types=initial_type)

with open("../models/model.onnx", "wb") as f:
    f.write(onnx_model.SerializeToString())

#Sauvegarder paramètres modèle
params = {
    "feature_order": list(X.columns),
    "model_type": "RandomForestRegressor",
    "rmse": rmse
}

with open("../models/model_params.json", "w") as f:
    json.dump(params, f, indent=2)

print("✅ Modèle ONNX généré avec succès")
