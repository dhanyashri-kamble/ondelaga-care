from severity import estimate_severity
from localization import build_localized_output
from fastapi import FastAPI, UploadFile, File
from PIL import Image
import io
import base64
import numpy as np
import torch
from torchvision import transforms
from torchvision.models import mobilenet_v3_large, efficientnet_b0


# ============================================================
# FASTAPI APP
# ============================================================

app = FastAPI(
    title="Ondelaga Plant Health API",
    description="Offline backend API for Ondelaga leaf health diagnosis",
    version="1.0.0"
)


# ============================================================
# DEVICE
# ============================================================

device = torch.device(
    "cuda" if torch.cuda.is_available() else "cpu"
)

print("Using device:", device)


# ============================================================
# COMMON IMAGE PREPROCESSING
# ============================================================

image_transform = transforms.Compose([
    transforms.Resize((224, 224)),
    transforms.ToTensor(),
    transforms.Normalize(
        mean=[0.485, 0.456, 0.406],
        std=[0.229, 0.224, 0.225]
    )
])


# ============================================================
# MODEL 1
# LEAF VS NOT_LEAF
# EfficientNet-B0
# ============================================================

leaf_model = efficientnet_b0(weights=None)

leaf_model.classifier[1] = torch.nn.Linear(
    leaf_model.classifier[1].in_features,
    2
)

leaf_model_path = (
    "../models/efficientnet_b0_leaf_notleaf_clean_best.pth"
)

leaf_checkpoint = torch.load(
    leaf_model_path,
    map_location=device,
    weights_only=False
)

if isinstance(leaf_checkpoint, dict) and "model_state_dict" in leaf_checkpoint:

    leaf_model.load_state_dict(
        leaf_checkpoint["model_state_dict"]
    )

else:

    leaf_model.load_state_dict(leaf_checkpoint)


leaf_model = leaf_model.to(device)
leaf_model.eval()


# ============================================================
# MODEL 1 CLASS MAPPING
# ============================================================

leaf_classes = {
    0: "Leaf",
    1: "Not_Leaf"
}

print("Leaf/Not_Leaf Model loaded successfully!")
print("Leaf classes:", leaf_classes)


# ============================================================
# MODEL 2
# ONDELAGA VS NOT ONDELAGA
# ============================================================

binary_model = mobilenet_v3_large(weights=None)

binary_model.classifier[3] = torch.nn.Linear(
    binary_model.classifier[3].in_features,
    2
)

binary_model_path = (
    "../models/mobilenet_v3_large_binary_best.pth"
)

checkpoint = torch.load(
    binary_model_path,
    map_location=device,
    weights_only=False
)

if isinstance(checkpoint, dict) and "model_state_dict" in checkpoint:

    binary_model.load_state_dict(
        checkpoint["model_state_dict"]
    )

else:

    binary_model.load_state_dict(checkpoint)


binary_model = binary_model.to(device)
binary_model.eval()


# ============================================================
# MODEL 2 CLASS MAPPING
# ============================================================

binary_classes = {
    0: "Not Ondelaga",
    1: "Ondelaga"
}

print("Binary Model loaded successfully!")
print("Binary classes:", binary_classes)


# ============================================================
# MODEL 3
# ONDELAGA 8-CLASS CLASSIFICATION
# ============================================================

model3 = mobilenet_v3_large(weights=None)

model3.classifier[3] = torch.nn.Linear(
    model3.classifier[3].in_features,
    8
)

model3_path = (
    "../models/mobilenet_v3_large_8class_best.pth"
)

checkpoint3 = torch.load(
    model3_path,
    map_location=device,
    weights_only=False
)

if isinstance(checkpoint3, dict) and "model_state_dict" in checkpoint3:

    model3.load_state_dict(
        checkpoint3["model_state_dict"]
    )

else:

    model3.load_state_dict(checkpoint3)


model3 = model3.to(device)
model3.eval()


# ============================================================
# MODEL 3 CLASS MAPPING
# ============================================================

model3_classes = {

    0: "Low light intensity (LI)",

    1: "Nitrogen Deficiency (ND)",

    2: "Normal Leaf (NL)",

    3: "Phosphorus deficiency (PHD)",

    4: "Potassium Deficiency (PD)",

    5: "Red mite disease (RM)",

    6: "Water Deficiency (WD)",

    7: "Worm Creep Decease (WCD)"
}


print("Model 3 loaded successfully!")
print("Model 3 classes:", model3_classes)


# ============================================================
# OFFLINE RECOMMENDATION DATABASE
# ============================================================
#
# IMPORTANT:
# This dictionary is stored locally in the application.
# Therefore recommendations work WITHOUT INTERNET.
# ============================================================

recommendations = {

    # ========================================================
    # 1. LOW LIGHT INTENSITY
    # ========================================================

    "Low light intensity (LI)": {

        "display_name": "Low Light Intensity",
        "category": "Environmental Stress",

        "diagnosis": "Low light intensity",

        "cause": (
            "The plant may be receiving insufficient useful light "
            "for healthy growth, often because of prolonged shading "
            "or an unsuitable growing location."
        ),

        "symptoms": (
            "Leaves may appear pale or yellow and plant growth may "
            "become weak when the plant receives insufficient light."
        ),

        "immediate_action": (
            "Check whether the plant is heavily shaded. Gradually move "
            "or manage the plant so it receives more suitable filtered "
            "or indirect light without suddenly exposing stressed leaves "
            "to extreme conditions."
        ),

        "organic_management": (
            "Improve the growing environment first. Keep the root zone "
            "healthy using well-decomposed organic matter where suitable "
            "and maintain balanced routine plant care."
        ),

        "treatment_guidance": (
            "No chemical treatment is required solely for low-light stress. "
            "Do not apply extra fertilizer simply because the model detected "
            "a low-light pattern."
        ),

        "precaution": (
            "Avoid keeping the plant in excessively dark conditions and "
            "avoid sudden extreme changes in light exposure."
        ),

        "suggested_nutrient": (
            "No specific nutrient deficiency should be assumed from the image alone."
        ),

        "suggested_fertilizer": (
            "No corrective fertilizer is recommended solely for low-light "
            "symptoms. Maintain balanced nutrition according to locally "
            "appropriate agricultural guidance."
        ),

        "prevention": (
            "Maintain suitable light exposure, avoid prolonged deep shade, "
            "and regularly observe new leaves for colour and growth changes."
        ),

        "basic_care": (
            "Provide suitable indirect or filtered light, maintain appropriate "
            "soil moisture, and avoid prolonged waterlogging."
        ),

        "follow_up": (
            "Monitor newly emerging leaves after improving light conditions "
            "and re-scan the plant if symptoms persist."
        ),

        "action_plan": [
            "Inspect the plant location for excessive shade.",
            "Improve suitable light exposure gradually.",
            "Maintain appropriate soil moisture and drainage.",
            "Avoid unnecessary corrective fertilizer.",
            "Monitor newly emerging leaves.",
            "Re-scan the plant during follow-up."
        ]
    },


    # ========================================================
    # 2. NITROGEN DEFICIENCY
    # ========================================================

    "Nitrogen Deficiency (ND)": {

        "display_name": "Nitrogen Deficiency",
        "category": "Nutrient Deficiency",

        "diagnosis": "Nitrogen deficiency",

        "cause": (
            "Possible causes include inadequate available nitrogen, low soil "
            "fertility, poor root activity, nutrient imbalance, or conditions "
            "that reduce nutrient uptake."
        ),

        "symptoms": (
            "Leaves may appear pale yellow. Yellowing may progress toward "
            "the leaf tips and margins, especially in older leaves, and "
            "growth may become weak."
        ),

        "immediate_action": (
            "Check soil moisture, drainage, root-zone condition, and overall "
            "plant nutrition. Where possible, confirm nutrient status before "
            "making a corrective nutrient application."
        ),

        "organic_management": (
            "Support soil fertility with well-decomposed organic matter or "
            "locally appropriate organic nutrient sources as part of balanced "
            "nutrient management."
        ),

        "treatment_guidance": (
            "If nitrogen deficiency is confirmed, use an appropriate "
            "nitrogen-containing nutrient source according to soil assessment, "
            "product-label directions, and local agricultural recommendations. "
            "Avoid excessive nitrogen application."
        ),

        "precaution": (
            "Confirm nitrogen status when possible before applying additional "
            "nitrogen. Excess nitrogen can produce weak, imbalanced growth."
        ),

        "suggested_nutrient": "Nitrogen (N)",

        "suggested_fertilizer": (
            "Use a suitable nitrogen-containing fertilizer or well-decomposed "
            "organic manure according to soil-test recommendations and crop needs."
        ),

        "prevention": (
            "Maintain balanced nutrition, suitable soil organic matter, healthy "
            "roots, adequate moisture, and regular plant monitoring."
        ),

        "basic_care": (
            "Maintain adequate soil moisture, support healthy root growth, and "
            "monitor new leaf development after corrective management."
        ),

        "follow_up": (
            "Observe whether newer leaves develop healthier colour and growth, "
            "then re-scan the plant to compare progress."
        ),

        "action_plan": [
            "Inspect older and newer leaves for yellowing patterns.",
            "Check soil moisture, drainage, and root-zone condition.",
            "Confirm nutrient status where possible.",
            "Apply only locally appropriate balanced nutrient management.",
            "Monitor new leaf growth for improvement.",
            "Re-scan the plant during follow-up."
        ]
    },


    # ========================================================
    # 3. NORMAL LEAF
    # ========================================================

    "Normal Leaf (NL)": {

        "display_name": "Normal Healthy Leaf",
        "category": "Normal",

        "diagnosis": "Normal healthy leaf",

        "cause": (
            "No target disease, nutrient-deficiency, or environmental-stress "
            "pattern was detected among the classes recognized by the model."
        ),

        "symptoms": (
            "The leaf appears consistent with the normal class, with healthy "
            "green colour and no major target abnormality detected by the model."
        ),

        "immediate_action": (
            "No corrective treatment is indicated by this scan. Continue normal "
            "plant care and routine observation."
        ),

        "organic_management": (
            "Maintain healthy soil organic matter and routine balanced care "
            "appropriate for the growing system."
        ),

        "treatment_guidance": (
            "No disease or deficiency treatment is recommended from this image."
        ),

        "precaution": (
            "Do not apply corrective fertilizer or pest treatment simply because "
            "the plant was scanned."
        ),

        "suggested_nutrient": "No specific corrective nutrient indicated.",

        "suggested_fertilizer": (
            "No corrective fertilizer is recommended from the image. Maintain "
            "routine balanced nutrition according to locally appropriate guidance."
        ),

        "prevention": (
            "Maintain suitable light, moisture, drainage, cleanliness, and balanced "
            "nutrition. Inspect plants regularly for early changes."
        ),

        "basic_care": (
            "Maintain suitable light, soil moisture, drainage, and regularly "
            "monitor the plant for changes in colour, growth, pests, or disease."
        ),

        "follow_up": (
            "Continue routine monitoring and re-scan if visible symptoms appear."
        ),

        "action_plan": [
            "Continue the current healthy care routine.",
            "Maintain suitable moisture and drainage.",
            "Maintain suitable light exposure.",
            "Avoid unnecessary fertilizer or pest treatment.",
            "Inspect the plant regularly.",
            "Re-scan only if symptoms appear or for progress tracking."
        ]
    },


    # ========================================================
    # 4. PHOSPHORUS DEFICIENCY
    # ========================================================

    "Phosphorus deficiency (PHD)": {

        "display_name": "Phosphorus Deficiency",
        "category": "Nutrient Deficiency",

        "diagnosis": "Phosphorus deficiency",

        "cause": (
            "Possible causes include low available phosphorus, nutrient imbalance, "
            "unfavourable root-zone conditions, or poor nutrient uptake."
        ),

        "symptoms": (
            "Possible symptoms include reduced or stunted growth, dark-green or "
            "purplish leaf coloration, and poor root development."
        ),

        "immediate_action": (
            "Inspect overall plant growth and root-zone conditions. Where possible, "
            "check soil nutrient status before making a corrective application."
        ),

        "organic_management": (
            "Maintain healthy soil organic matter using well-decomposed organic "
            "materials where appropriate and support good root-zone conditions."
        ),

        "treatment_guidance": (
            "If phosphorus deficiency is confirmed, use an appropriate phosphorus "
            "source according to soil assessment, product-label instructions, and "
            "local agricultural recommendations. Avoid excessive phosphorus use."
        ),

        "precaution": (
            "Confirm phosphorus status when possible before applying additional "
            "phosphorus. Excessive phosphorus can contribute to nutrient imbalance."
        ),

        "suggested_nutrient": "Phosphorus (P)",

        "suggested_fertilizer": (
            "Use an appropriate phosphorus-containing fertilizer according to "
            "soil-test recommendations. Well-decomposed organic manure can also "
            "support balanced nutrient management."
        ),

        "prevention": (
            "Maintain balanced nutrition, healthy roots, suitable soil moisture, "
            "good drainage, and appropriate soil conditions."
        ),

        "basic_care": (
            "Maintain suitable soil moisture and drainage, support healthy root "
            "conditions, and monitor new growth after nutrient management."
        ),

        "follow_up": (
            "Monitor new growth and overall plant vigour, then re-scan to compare "
            "the condition after the follow-up period."
        ),

        "action_plan": [
            "Inspect growth and leaf colour changes.",
            "Check soil moisture, drainage, and root-zone condition.",
            "Confirm phosphorus status where possible.",
            "Use only locally appropriate balanced nutrient correction.",
            "Monitor new growth for improvement.",
            "Re-scan the plant during follow-up."
        ]
    },


    # ========================================================
    # 5. POTASSIUM DEFICIENCY
    # ========================================================

    "Potassium Deficiency (PD)": {

        "display_name": "Potassium Deficiency",
        "category": "Nutrient Deficiency",

        "diagnosis": "Potassium deficiency",

        "cause": (
            "Possible causes include inadequate available potassium, nutrient "
            "imbalance, unsuitable soil conditions, or reduced root uptake."
        ),

        "symptoms": (
            "Older leaves may develop yellowing beginning around the leaf margins "
            "and tips. Leaf edges may become dry in more severe cases."
        ),

        "immediate_action": (
            "Inspect older leaves, check moisture and drainage, and review overall "
            "nutrient management. Confirm nutrient status where possible."
        ),

        "organic_management": (
            "Maintain healthy soil organic matter and balanced nutrition using "
            "locally appropriate organic nutrient sources where suitable."
        ),

        "treatment_guidance": (
            "If potassium deficiency is confirmed, use an appropriate potassium "
            "source according to soil assessment, product-label instructions, and "
            "local agricultural recommendations. Avoid unbalanced application."
        ),

        "precaution": (
            "Confirm potassium status when possible before applying additional "
            "potassium fertilizer. Avoid excessive or unbalanced fertilizer use."
        ),

        "suggested_nutrient": "Potassium (K)",

        "suggested_fertilizer": (
            "Use a suitable potassium-containing fertilizer according to soil-test "
            "recommendations and crop nutrient requirements."
        ),

        "prevention": (
            "Maintain balanced plant nutrition, consistent moisture, good drainage, "
            "and a healthy root zone."
        ),

        "basic_care": (
            "Maintain adequate soil moisture and drainage, avoid excessive "
            "fertilization, and monitor older and newly developing leaves."
        ),

        "follow_up": (
            "Monitor whether new leaf growth remains healthy and re-scan the plant "
            "to compare progress."
        ),

        "action_plan": [
            "Inspect older leaves for marginal yellowing or drying.",
            "Check soil moisture, drainage, and growing conditions.",
            "Confirm potassium status where possible.",
            "Use only locally appropriate balanced nutrient correction.",
            "Monitor new leaf growth.",
            "Re-scan the plant during follow-up."
        ]
    },


    # ========================================================
    # 6. RED MITE DISEASE
    # ========================================================

    "Red mite disease (RM)": {

        "display_name": "Suspected Red Mite Damage",
        "category": "Pest / Disease-like Damage",

        "diagnosis": "Suspected red mite infestation or damage",

        "cause": (
            "The model detected a visual pattern consistent with the red-mite "
            "damage class. Actual mite presence should be confirmed by inspecting "
            "the plant, especially the underside of leaves."
        ),

        "symptoms": (
            "Mite feeding may cause pale or yellow speckling on leaves. Severe "
            "infestation may result in leaf drying and loss."
        ),

        "immediate_action": (
            "Inspect both sides of affected leaves and nearby plants for mites, "
            "fine webbing, or similar damage. Isolate heavily affected material "
            "where practical and remove severely damaged leaves if appropriate."
        ),

        "organic_management": (
            "Use non-chemical integrated pest-management measures such as plant "
            "inspection, sanitation, removal of heavily affected material, and "
            "reducing plant stress. Seek locally approved biological or organic "
            "management advice if mites are confirmed."
        ),

        "treatment_guidance": (
            "Do not apply a pesticide solely from the image prediction. If mites "
            "are confirmed and treatment is needed, follow the product label and "
            "local agricultural-extension guidance for an approved mite-management "
            "product."
        ),

        "precaution": (
            "Inspect neighbouring plants and avoid unnecessary pesticide use. "
            "Confirm the pest before treatment."
        ),

        "suggested_nutrient": "No specific nutrient corrects mite infestation.",

        "suggested_fertilizer": (
            "Do not use fertilizer as a treatment for mites. Maintain balanced "
            "plant nutrition according to locally appropriate guidance."
        ),

        "prevention": (
            "Inspect plants regularly, maintain plant hygiene, reduce plant stress, "
            "and monitor nearby plants for early signs of similar damage."
        ),

        "basic_care": (
            "Maintain appropriate moisture and growing conditions, remove badly "
            "damaged material where suitable, and use integrated pest-management "
            "practices if infestation is confirmed."
        ),

        "follow_up": (
            "Re-check both sides of leaves and re-scan the plant after management "
            "to determine whether visible damage is progressing."
        ),

        "action_plan": [
            "Inspect both sides of affected leaves.",
            "Check nearby plants for similar symptoms or webbing.",
            "Remove heavily damaged material where appropriate.",
            "Use non-chemical integrated pest-management measures first.",
            "If treatment is necessary, follow locally approved expert guidance.",
            "Re-scan and monitor the plant during follow-up."
        ]
    },


    # ========================================================
    # 7. WATER DEFICIENCY
    # ========================================================

    "Water Deficiency (WD)": {

        "display_name": "Water Deficiency / Water Stress",
        "category": "Environmental Stress",

        "diagnosis": "Water deficiency / water stress",

        "cause": (
            "Possible causes include insufficient irrigation, irregular watering, "
            "rapid moisture loss, hot conditions, or a root zone that cannot supply "
            "enough water to the plant."
        ),

        "symptoms": (
            "Leaves may wilt, become dry, droop, or lose their normal healthy appearance."
        ),

        "immediate_action": (
            "Check soil moisture and drainage. If the root zone is genuinely dry, "
            "restore suitable moisture gradually rather than overwatering."
        ),

        "organic_management": (
            "Improve moisture retention using locally appropriate organic matter "
            "or mulching practices where suitable, while maintaining good drainage."
        ),

        "treatment_guidance": (
            "No chemical treatment is required solely for water stress. Correct "
            "the irrigation and growing conditions first."
        ),

        "precaution": (
            "Check soil moisture before irrigation. Avoid both prolonged dryness "
            "and excessive watering or waterlogging."
        ),

        "suggested_nutrient": (
            "No specific fertilizer should be assumed to correct water stress."
        ),

        "suggested_fertilizer": (
            "No corrective fertilizer is recommended solely for water stress. "
            "Restore suitable moisture conditions first."
        ),

        "prevention": (
            "Maintain a consistent watering routine, suitable drainage, appropriate "
            "moisture retention, and closer monitoring during hot or dry periods."
        ),

        "basic_care": (
            "Provide appropriate irrigation when the soil is dry, maintain good "
            "drainage, and monitor the plant during hot or dry periods."
        ),

        "follow_up": (
            "Observe whether leaf posture and new growth improve after moisture "
            "conditions are corrected, then re-scan the plant."
        ),

        "action_plan": [
            "Check soil/root-zone moisture.",
            "Check drainage and recent watering conditions.",
            "Restore suitable moisture gradually if the root zone is dry.",
            "Avoid overwatering or waterlogging.",
            "Monitor leaf posture and new growth.",
            "Re-scan the plant during follow-up."
        ]
    },


    # ========================================================
    # 8. WORM CREEP DISEASE
    # ========================================================

    "Worm Creep Decease (WCD)": {

        "display_name": "Suspected Worm / Caterpillar Damage",
        "category": "Pest / Disease-like Damage",

        "diagnosis": "Suspected worm or caterpillar feeding damage",

        "cause": (
            "The model detected a visual pattern consistent with the worm/caterpillar "
            "damage class. Actual pest presence should be confirmed by inspecting "
            "the plant for larvae, fresh feeding, or damaged leaf tissue."
        ),

        "symptoms": (
            "Feeding may produce holes, missing leaf portions, irregular damaged "
            "edges, or visible injury to young and mature leaves."
        ),

        "immediate_action": (
            "Inspect affected and nearby leaves for larvae or fresh feeding damage. "
            "Remove severely damaged material where appropriate and maintain field "
            "or container hygiene."
        ),

        "organic_management": (
            "Use non-chemical integrated pest-management measures such as regular "
            "inspection, manual removal where practical, sanitation, and removal "
            "of heavily damaged material. Seek locally approved biological or "
            "organic pest-management guidance when needed."
        ),

        "treatment_guidance": (
            "Do not apply a pesticide solely from the image prediction. If a pest "
            "is confirmed and treatment is necessary, follow an approved product "
            "label and local agricultural-extension guidance."
        ),

        "precaution": (
            "Confirm the pest before treatment and inspect neighbouring plants for "
            "similar feeding damage."
        ),

        "suggested_nutrient": (
            "No specific nutrient or fertilizer treats caterpillar feeding damage."
        ),

        "suggested_fertilizer": (
            "Do not use fertilizer as a pest treatment. Maintain balanced plant nutrition."
        ),

        "prevention": (
            "Inspect plants regularly, maintain growing-area hygiene, remove badly "
            "affected material when appropriate, and identify pest activity early."
        ),

        "basic_care": (
            "Monitor the plant regularly for fresh feeding damage, maintain healthy "
            "growing conditions, and use integrated pest-management practices if "
            "the pest is confirmed."
        ),

        "follow_up": (
            "Check for new feeding damage and re-scan the plant after management "
            "to compare the visible condition."
        ),

        "action_plan": [
            "Inspect affected and nearby leaves for larvae or fresh feeding.",
            "Remove badly damaged material where appropriate.",
            "Maintain field/container hygiene.",
            "Use non-chemical integrated pest-management measures first.",
            "If treatment is necessary, follow locally approved expert guidance.",
            "Re-scan and monitor the plant during follow-up."
        ]
    }
}


# ============================================================
# GRAD-CAM HELPERS
# MODEL 3 (MobileNetV3-Large 8-Class)
# ============================================================

def _normalize_heatmap(heatmap):
    heatmap = np.maximum(heatmap, 0)

    max_value = float(heatmap.max())

    if max_value > 0:
        heatmap = heatmap / max_value

    return heatmap


def _heatmap_to_rgb(heatmap):
    """
    Lightweight offline heatmap colorizer.
    Blue -> Cyan -> Yellow -> Red.
    No OpenCV dependency required.
    """
    heatmap = np.clip(heatmap, 0.0, 1.0)

    r = np.clip(1.5 - np.abs(4.0 * heatmap - 3.0), 0.0, 1.0)
    g = np.clip(1.5 - np.abs(4.0 * heatmap - 2.0), 0.0, 1.0)
    b = np.clip(1.5 - np.abs(4.0 * heatmap - 1.0), 0.0, 1.0)

    rgb = np.stack([r, g, b], axis=-1)

    return (rgb * 255).astype(np.uint8)


def generate_model3_gradcam(image, target_class=None):
    """
    Generates Grad-CAM for the already-trained Model 3.
    No retraining is required.
    """

    activations = {}
    gradients = {}

    target_layer = model3.features[-1]

    def forward_hook(module, inputs, output):
        activations["value"] = output.detach()

    def backward_hook(module, grad_input, grad_output):
        gradients["value"] = grad_output[0].detach()

    forward_handle = target_layer.register_forward_hook(
        forward_hook
    )

    backward_handle = target_layer.register_full_backward_hook(
        backward_hook
    )

    try:
        model3.zero_grad(set_to_none=True)

        input_tensor = image_transform(image).unsqueeze(0).to(device)

        output = model3(input_tensor)

        probabilities = torch.softmax(
            output,
            dim=1
        )

        if target_class is None:
            target_class = int(
                torch.argmax(
                    probabilities,
                    dim=1
                ).item()
            )

        target_score = output[
            0,
            target_class
        ]

        target_score.backward()

        feature_maps = activations["value"][0]

        grads = gradients["value"][0]

        weights = grads.mean(
            dim=(1, 2)
        )

        cam = torch.sum(
            weights[:, None, None] * feature_maps,
            dim=0
        )

        cam = torch.relu(cam)

        cam = cam.detach().cpu().numpy()

        cam = _normalize_heatmap(cam)

        # Resize heatmap to original image size
        heatmap_pil = Image.fromarray(
            (cam * 255).astype(np.uint8),
            mode="L"
        )

        heatmap_pil = heatmap_pil.resize(
            image.size,
            Image.Resampling.BILINEAR
        )

        heatmap = (
            np.asarray(
                heatmap_pil
            ).astype(np.float32)
            / 255.0
        )

        heatmap_rgb = _heatmap_to_rgb(
            heatmap
        )

        original = np.asarray(
            image.convert("RGB")
        ).astype(np.float32)

        # Stronger overlay only where Grad-CAM activation is high
        alpha = (
            0.55
            * heatmap[..., None]
        )

        overlay = (
            original * (1.0 - alpha)
            + heatmap_rgb.astype(np.float32) * alpha
        )

        overlay = np.clip(
            overlay,
            0,
            255
        ).astype(np.uint8)

        overlay_image = Image.fromarray(
            overlay,
            mode="RGB"
        )

        buffer = io.BytesIO()

        overlay_image.save(
            buffer,
            format="PNG"
        )

        gradcam_base64 = base64.b64encode(
            buffer.getvalue()
        ).decode("utf-8")

        confidence = float(
            probabilities[
                0,
                target_class
            ].item()
        )

        return {
            "target_class": target_class,
            "target_label": model3_classes[target_class],
            "confidence": round(
                confidence * 100,
                2
            ),
            "gradcam_image_base64": gradcam_base64
        }

    finally:
        forward_handle.remove()
        backward_handle.remove()


# ============================================================
# HOME ROUTE
# ============================================================

@app.get("/")
def home():

    return {
        "message": "Ondelaga API is running successfully!",
        "mode": "Offline",
        "models": [
            "EfficientNet-B0 Leaf vs Not_Leaf",
            "MobileNetV3-Large Binary",
            "MobileNetV3-Large 8-Class"
        ]
    }


# ============================================================
# HEALTH CHECK
# ============================================================

@app.get("/health")
def health_check():

    return {

        "status": "healthy",

        "mode": "offline",

        "model_1": "EfficientNet-B0 Leaf vs Not_Leaf",

        "model_2": "MobileNetV3-Large Binary",

        "model_3": "MobileNetV3-Large 8-Class",

        "recommendations": "Available Offline"
    }


# ============================================================
# MODEL 1 PREDICTION
# LEAF VS NOT_LEAF
# ============================================================

@app.post("/predict-leaf")
async def predict_leaf(
    file: UploadFile = File(...)
):

    image_bytes = await file.read()

    try:

        image = Image.open(
            io.BytesIO(image_bytes)
        ).convert("RGB")

    except Exception:

        return {
            "success": False,
            "message": "Invalid image file."
        }


    input_tensor = image_transform(image)

    input_tensor = input_tensor.unsqueeze(0)

    input_tensor = input_tensor.to(device)


    with torch.no_grad():

        output = leaf_model(input_tensor)

        probabilities = torch.softmax(
            output,
            dim=1
        )

        confidence, predicted_class = torch.max(
            probabilities,
            dim=1
        )


    predicted_class = predicted_class.item()

    confidence = confidence.item()

    prediction = leaf_classes[
        predicted_class
    ]


    return {

        "success": True,

        "prediction": prediction,

        "confidence": round(
            confidence * 100,
            2
        )
    }


# ============================================================
# MODEL 2 PREDICTION
# ONDELAGA VS NOT ONDELAGA
# ============================================================

@app.post("/predict-binary")
async def predict_binary(
    file: UploadFile = File(...)
):

    image_bytes = await file.read()

    try:

        image = Image.open(
            io.BytesIO(image_bytes)
        ).convert("RGB")

    except Exception:

        return {
            "success": False,
            "message": "Invalid image file."
        }


    input_tensor = image_transform(image)

    input_tensor = input_tensor.unsqueeze(0)

    input_tensor = input_tensor.to(device)


    with torch.no_grad():

        output = binary_model(input_tensor)

        probabilities = torch.softmax(
            output,
            dim=1
        )

        confidence, predicted_class = torch.max(
            probabilities,
            dim=1
        )


    predicted_class = predicted_class.item()

    confidence = confidence.item()

    prediction = binary_classes[
        predicted_class
    ]


    return {

        "success": True,

        "prediction": prediction,

        "confidence": round(
            confidence * 100,
            2
        )
    }


# ============================================================
# MODEL 3 PREDICTION
# 8-CLASS CLASSIFICATION
# ============================================================

@app.post("/predict-ondelaga")
async def predict_ondelaga(
    file: UploadFile = File(...)
):

    image_bytes = await file.read()

    try:

        image = Image.open(
            io.BytesIO(image_bytes)
        ).convert("RGB")

    except Exception:

        return {
            "success": False,
            "message": "Invalid image file."
        }


    input_tensor = image_transform(image)

    input_tensor = input_tensor.unsqueeze(0)

    input_tensor = input_tensor.to(device)


    with torch.no_grad():

        output = model3(input_tensor)

        probabilities = torch.softmax(
            output,
            dim=1
        )

        confidence, predicted_class = torch.max(
            probabilities,
            dim=1
        )


    predicted_class = predicted_class.item()

    confidence = confidence.item()

    prediction = model3_classes[
        predicted_class
    ]


    return {

        "success": True,

        "prediction": prediction,

        "class_id": predicted_class,

        "confidence": round(
            confidence * 100,
            2
        ),

        "recommendation": recommendations[
            prediction
        ]
    }



# ============================================================
# GRAD-CAM PREDICTION
#
# Uses the same 3-stage gate:
# MODEL 1 -> MODEL 2 -> MODEL 3
#
# Grad-CAM is generated ONLY when:
# 1) image is a Leaf
# 2) image is Ondelaga
#
# Existing /predict endpoint remains unchanged.
# ============================================================

@app.post("/predict-gradcam")
async def predict_gradcam(
    file: UploadFile = File(...)
):

    image_bytes = await file.read()

    try:
        image = Image.open(
            io.BytesIO(image_bytes)
        ).convert("RGB")

    except Exception:
        return {
            "success": False,
            "message": "Invalid image file."
        }


    # ========================================================
    # STAGE 1
    # LEAF VS NOT_LEAF
    # ========================================================

    leaf_input = image_transform(image).unsqueeze(0).to(device)

    with torch.no_grad():

        leaf_output = leaf_model(
            leaf_input
        )

        leaf_probabilities = torch.softmax(
            leaf_output,
            dim=1
        )

        leaf_confidence, leaf_prediction = torch.max(
            leaf_probabilities,
            dim=1
        )

    leaf_prediction = int(
        leaf_prediction.item()
    )

    leaf_confidence = float(
        leaf_confidence.item()
    )

    if leaf_prediction == 1:

        return {
            "success": True,
            "plant": "Not a Leaf",
            "prediction": "Not a Leaf",
            "leaf_confidence": round(
                leaf_confidence * 100,
                2
            ),
            "gradcam_available": False,
            "message": (
                "Grad-CAM is generated only for Ondelaga "
                "diagnosis after the image passes all earlier stages."
            )
        }


    # ========================================================
    # STAGE 2
    # ONDELAGA VS NOT ONDELAGA
    # ========================================================

    binary_input = image_transform(image).unsqueeze(0).to(device)

    with torch.no_grad():

        binary_output = binary_model(
            binary_input
        )

        binary_probabilities = torch.softmax(
            binary_output,
            dim=1
        )

        binary_confidence, binary_prediction = torch.max(
            binary_probabilities,
            dim=1
        )

    binary_prediction = int(
        binary_prediction.item()
    )

    binary_confidence = float(
        binary_confidence.item()
    )

    if binary_prediction == 0:

        return {
            "success": True,
            "plant": "Not Ondelaga",
            "prediction": "Not Ondelaga",
            "leaf_confidence": round(
                leaf_confidence * 100,
                2
            ),
            "binary_confidence": round(
                binary_confidence * 100,
                2
            ),
            "gradcam_available": False,
            "message": (
                "A leaf was detected, but it is not identified "
                "as Ondelaga. Grad-CAM diagnosis was not generated."
            )
        }


    # ========================================================
    # STAGE 3
    # 8-CLASS DIAGNOSIS + GRAD-CAM
    # ========================================================

    gradcam_result = generate_model3_gradcam(
        image=image
    )

    model3_result = gradcam_result[
        "target_label"
    ]

    recommendation = recommendations[
        model3_result
    ]

    # ========================================================
    # VISUAL SEVERITY ESTIMATION
    # ========================================================

    severity_result = estimate_severity(
        image,
        model3_result
    )

    localized = build_localized_output(
        model3_result,
        recommendation,
        severity_result
    )

    return {
        "success": True,

        "plant": "Ondelaga",

        "prediction": model3_result,

        "leaf_confidence": round(
            leaf_confidence * 100,
            2
        ),

        "binary_confidence": round(
            binary_confidence * 100,
            2
        ),

        "diagnosis_confidence": gradcam_result[
            "confidence"
        ],

        "affected_percentage": severity_result[
            "affected_percentage"
        ],

        "severity": severity_result[
            "severity"
        ],

        "severity_action": severity_result[
            "severity_action"
        ],

        "severity_method": severity_result[
            "severity_method"
        ],

        "severity_note": severity_result[
            "severity_note"
        ],

        "display_name": recommendation[
            "display_name"
        ],

        "category": recommendation[
            "category"
        ],

        "diagnosis": recommendation[
            "diagnosis"
        ],

        "cause": recommendation[
            "cause"
        ],

        "symptoms": recommendation[
            "symptoms"
        ],

        "immediate_action": recommendation[
            "immediate_action"
        ],

        "organic_management": recommendation[
            "organic_management"
        ],

        "treatment_guidance": recommendation[
            "treatment_guidance"
        ],

        "precaution": recommendation[
            "precaution"
        ],

        "suggested_nutrient": recommendation[
            "suggested_nutrient"
        ],

        "suggested_fertilizer": recommendation[
            "suggested_fertilizer"
        ],

        "prevention": recommendation[
            "prevention"
        ],

        "basic_care": recommendation[
            "basic_care"
        ],

        "follow_up": recommendation[
            "follow_up"
        ],

        "action_plan": recommendation[
            "action_plan"
        ],

        "localized": localized,

        "recommendation_source": "Offline local knowledge base",

        "gradcam_available": True,

        "gradcam_image_format": "PNG",

        "gradcam_image_base64": gradcam_result[
            "gradcam_image_base64"
        ]
    }


# ============================================================
# COMBINED PREDICTION
#
# MODEL 1 → MODEL 2 → MODEL 3 → RECOMMENDATION
#
# MODEL 1:
# Leaf / Not_Leaf
#
# MODEL 2:
# Ondelaga / Not Ondelaga
#
# MODEL 3:
# 8-class Ondelaga diagnosis
# ============================================================

@app.post("/predict")
async def predict(
    file: UploadFile = File(...)
):

    # ========================================================
    # READ IMAGE
    # ========================================================

    image_bytes = await file.read()


    # ========================================================
    # OPEN IMAGE
    # ========================================================

    try:

        image = Image.open(
            io.BytesIO(image_bytes)
        ).convert("RGB")

    except Exception:

        return {

            "success": False,

            "message": "Invalid image file."
        }


    # ========================================================
    # STEP 1
    # MODEL 1
    # LEAF VS NOT_LEAF
    # ========================================================

    leaf_input = image_transform(image)

    leaf_input = leaf_input.unsqueeze(0)

    leaf_input = leaf_input.to(device)


    with torch.no_grad():

        leaf_output = leaf_model(
            leaf_input
        )

        leaf_probabilities = torch.softmax(
            leaf_output,
            dim=1
        )

        leaf_confidence, leaf_prediction = torch.max(
            leaf_probabilities,
            dim=1
        )


    leaf_prediction = leaf_prediction.item()

    leaf_confidence = leaf_confidence.item()

    leaf_result = leaf_classes[
        leaf_prediction
    ]


    # ========================================================
    # NOT A LEAF
    #
    # IMPORTANT:
    # MODEL 2 AND MODEL 3 WILL NOT RUN.
    # ========================================================

    if leaf_prediction == 1:

        return {

            "success": True,

            "plant": "Not a Leaf",

            "prediction": "Not a Leaf",

            "confidence": round(
                leaf_confidence * 100,
                2
            ),

            "leaf_confidence": round(
                leaf_confidence * 100,
                2
            ),

            "diagnosis": "Not available",

            "symptoms": (
                "The uploaded image is not identified as a leaf."
            ),

            "precaution": (
                "Please upload a clear image containing a leaf."
            ),

            "suggested_nutrient": "Not applicable",

            "suggested_fertilizer": "Not applicable",

            "basic_care": "Not applicable",

            "message": (
                "The uploaded image is not identified as a leaf."
            )
        }


    # ========================================================
    # STEP 2
    # MODEL 2
    # ONDELAGA VS NOT ONDELAGA
    # ========================================================

    binary_input = image_transform(image)

    binary_input = binary_input.unsqueeze(0)

    binary_input = binary_input.to(device)


    with torch.no_grad():

        binary_output = binary_model(
            binary_input
        )

        binary_probabilities = torch.softmax(
            binary_output,
            dim=1
        )

        binary_confidence, binary_prediction = torch.max(
            binary_probabilities,
            dim=1
        )


    binary_prediction = binary_prediction.item()

    binary_confidence = binary_confidence.item()

    binary_result = binary_classes[
        binary_prediction
    ]


    # ========================================================
    # LEAF, BUT NOT ONDELAGA
    #
    # IMPORTANT:
    # MODEL 3 WILL NOT RUN.
    # ========================================================

    if binary_prediction == 0:

        return {

            "success": True,

            "plant": "Not Ondelaga",

            "prediction": "Not Ondelaga",

            "confidence": round(
                binary_confidence * 100,
                2
            ),

            "leaf_confidence": round(
                leaf_confidence * 100,
                2
            ),

            "binary_confidence": round(
                binary_confidence * 100,
                2
            ),

            "diagnosis": "Not available",

            "symptoms": (
                "The uploaded image is identified as a leaf, "
                "but it is not identified as Ondelaga."
            ),

            "precaution": (
                "Please upload a clear image of an Ondelaga leaf "
                "for Ondelaga health diagnosis."
            ),

            "suggested_nutrient": "Not applicable",

            "suggested_fertilizer": "Not applicable",

            "basic_care": "Not applicable",

            "message": (
                "A leaf was detected, but it is not identified "
                "as an Ondelaga plant."
            )
        }


    # ========================================================
    # STEP 3
    # MODEL 3
    # 8-CLASS ONDELAGA DIAGNOSIS
    # ========================================================

    model3_input = image_transform(image)

    model3_input = model3_input.unsqueeze(0)

    model3_input = model3_input.to(device)


    with torch.no_grad():

        model3_output = model3(
            model3_input
        )

        model3_probabilities = torch.softmax(
            model3_output,
            dim=1
        )

        model3_confidence, model3_prediction = torch.max(
            model3_probabilities,
            dim=1
        )


    model3_prediction = model3_prediction.item()

    model3_confidence = model3_confidence.item()

    model3_result = model3_classes[
        model3_prediction
    ]


    # ========================================================
    # GET OFFLINE RECOMMENDATION
    # ========================================================

    recommendation = recommendations[
        model3_result
    ]

    # ========================================================
    # VISUAL SEVERITY ESTIMATION
    # ========================================================

    severity_result = estimate_severity(
        image,
        model3_result
    )

    localized = build_localized_output(
        model3_result,
        recommendation,
        severity_result
    )


    # ========================================================
    # FINAL RESPONSE
    # ========================================================

    return {

        "success": True,

        "plant": "Ondelaga",

        "prediction": model3_result,

        "leaf_confidence": round(
            leaf_confidence * 100,
            2
        ),

        "binary_confidence": round(
            binary_confidence * 100,
            2
        ),

        "diagnosis_confidence": round(
            model3_confidence * 100,
            2
        ),

        "affected_percentage": severity_result[
            "affected_percentage"
        ],

        "severity": severity_result[
            "severity"
        ],

        "severity_action": severity_result[
            "severity_action"
        ],

        "severity_method": severity_result[
            "severity_method"
        ],

        "severity_note": severity_result[
            "severity_note"
        ],

        "display_name": recommendation[
            "display_name"
        ],

        "category": recommendation[
            "category"
        ],

        "diagnosis": recommendation[
            "diagnosis"
        ],

        "cause": recommendation[
            "cause"
        ],

        "symptoms": recommendation[
            "symptoms"
        ],

        "immediate_action": recommendation[
            "immediate_action"
        ],

        "organic_management": recommendation[
            "organic_management"
        ],

        "treatment_guidance": recommendation[
            "treatment_guidance"
        ],

        "precaution": recommendation[
            "precaution"
        ],

        "suggested_nutrient": recommendation[
            "suggested_nutrient"
        ],

        "suggested_fertilizer": recommendation[
            "suggested_fertilizer"
        ],

        "prevention": recommendation[
            "prevention"
        ],

        "basic_care": recommendation[
            "basic_care"
        ],

        "follow_up": recommendation[
            "follow_up"
        ],

        "action_plan": recommendation[
            "action_plan"
        ],

        "localized": localized,

        "recommendation_source": "Offline local knowledge base"
    }