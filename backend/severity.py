import numpy as np
from PIL import Image


# ============================================================
# SEVERITY ESTIMATION
# ============================================================
#
# IMPORTANT:
# This is a practical visual-severity estimator for the project.
# It estimates the percentage of visibly abnormal leaf pixels.
# It is NOT a laboratory or agronomic diagnosis.
#
# Thresholds below are project-defined and can later be
# calibrated using expert-labelled severity data.
# ============================================================


def _rgb_to_hsv(rgb):
    """
    Convert an RGB uint8 image array to HSV-like values:
    H: 0..360
    S: 0..1
    V: 0..1
    """

    rgb = rgb.astype(np.float32) / 255.0

    r = rgb[..., 0]
    g = rgb[..., 1]
    b = rgb[..., 2]

    maxc = np.max(rgb, axis=-1)
    minc = np.min(rgb, axis=-1)
    delta = maxc - minc

    h = np.zeros_like(maxc)

    mask = delta > 1e-6

    rmax = (maxc == r) & mask
    gmax = (maxc == g) & mask
    bmax = (maxc == b) & mask

    h[rmax] = (
        60.0 * (((g[rmax] - b[rmax]) / delta[rmax]) % 6.0)
    )

    h[gmax] = (
        60.0 * (((b[gmax] - r[gmax]) / delta[gmax]) + 2.0)
    )

    h[bmax] = (
        60.0 * (((r[bmax] - g[bmax]) / delta[bmax]) + 4.0)
    )

    s = np.zeros_like(maxc)

    nonzero = maxc > 1e-6

    s[nonzero] = (
        delta[nonzero] / maxc[nonzero]
    )

    v = maxc

    return h, s, v


def _build_leaf_mask(rgb):
    """
    Create a simple foreground/leaf mask.

    This intentionally avoids OpenCV so your backend does not
    need another package.
    """

    h, s, v = _rgb_to_hsv(rgb)

    r = rgb[..., 0].astype(np.float32)
    g = rgb[..., 1].astype(np.float32)
    b = rgb[..., 2].astype(np.float32)

    greenness = g - ((r + b) / 2.0)

    # Covers green, yellow-green, yellow, brownish and reddish
    # leaf regions while rejecting many grey/white backgrounds.
    coloured_leaf = (
        (s > 0.10) &
        (v > 0.08)
    )

    vegetation_like = (
        (greenness > -45.0) &
        (v > 0.10)
    )

    mask = coloured_leaf & vegetation_like

    # If the mask is too small, use a conservative fallback.
    coverage = float(mask.mean())

    if coverage < 0.08:

        mask = (
            (s > 0.07) &
            (v > 0.08)
        )

    return mask


def _condition_abnormal_mask(rgb, condition):
    """
    Condition-aware visual symptom masks.

    These are heuristic visual rules, not medical/agronomic
    ground-truth rules.
    """

    h, s, v = _rgb_to_hsv(rgb)

    r = rgb[..., 0].astype(np.float32)
    g = rgb[..., 1].astype(np.float32)
    b = rgb[..., 2].astype(np.float32)

    yellow = (
        (h >= 30) &
        (h <= 85) &
        (s > 0.18) &
        (v > 0.25)
    )

    pale = (
        (s < 0.38) &
        (v > 0.48)
    )

    brown = (
        (
            ((h >= 5) & (h <= 35)) |
            ((r > g * 1.10) & (g > b * 1.05))
        ) &
        (s > 0.18) &
        (v > 0.12)
    )

    reddish = (
        (
            (h <= 20) |
            (h >= 335)
        ) &
        (s > 0.25) &
        (v > 0.15)
    )

    purple = (
        (h >= 275) &
        (h <= 335) &
        (s > 0.18)
    )

    very_dark = (
        v < 0.22
    )

    dull_green = (
        (h >= 70) &
        (h <= 165) &
        (s < 0.45) &
        (v < 0.62)
    )

    if condition == "Normal Leaf (NL)":
        return np.zeros(rgb.shape[:2], dtype=bool)

    if condition == "Nitrogen Deficiency (ND)":
        return yellow | pale

    if condition == "Phosphorus deficiency (PHD)":
        return purple | very_dark | dull_green

    if condition == "Potassium Deficiency (PD)":
        return yellow | brown

    if condition == "Red mite disease (RM)":
        return reddish | brown | pale

    if condition == "Water Deficiency (WD)":
        return brown | very_dark

    if condition == "Low light intensity (LI)":
        return pale | dull_green | yellow

    if condition == "Worm Creep Decease (WCD)":
        return brown | very_dark | reddish

    # Fallback for any future class
    return yellow | brown | reddish | purple | pale


def _severity_label(percentage):
    """
    Project-defined severity bands.

    These should later be calibrated with expert-labelled data.
    """

    if percentage <= 10.0:
        return "Mild"

    if percentage <= 30.0:
        return "Moderate"

    return "Severe"


def _severity_action(severity):
    if severity == "Mild":
        return (
            "Early-stage visual symptoms detected. "
            "Apply the condition-specific basic care recommendation "
            "and monitor the plant."
        )

    if severity == "Moderate":
        return (
            "A noticeable portion of the leaf appears affected. "
            "Follow the condition-specific management plan closely "
            "and re-scan the plant during follow-up."
        )

    return (
        "A large visible portion of the leaf appears affected. "
        "Follow the condition-specific management guidance and "
        "consider consultation with a qualified agricultural expert "
        "if symptoms continue or worsen."
    )


def estimate_severity(image, condition):
    """
    Parameters
    ----------
    image : PIL.Image.Image
        Original uploaded image.

    condition : str
        Model-3 predicted class name.

    Returns
    -------
    dict
        {
            "affected_percentage": float,
            "severity": str,
            "severity_action": str,
            "severity_method": str,
            "severity_note": str
        }
    """

    if condition == "Normal Leaf (NL)":

        return {
            "affected_percentage": 0.0,
            "severity": "Normal",
            "severity_action": (
                "No target abnormality was detected by the condition model."
            ),
            "severity_method": (
                "Condition-aware visual pixel analysis"
            ),
            "severity_note": (
                "Severity is a project-level visual estimate and not "
                "a laboratory measurement."
            )
        }

    work_image = image.convert("RGB").copy()

    # Keep processing lightweight for CPU/mobile-style backend use.
    max_side = 384

    if max(work_image.size) > max_side:

        work_image.thumbnail(
            (max_side, max_side),
            Image.Resampling.LANCZOS
        )

    rgb = np.asarray(
        work_image
    )

    leaf_mask = _build_leaf_mask(
        rgb
    )

    abnormal_mask = _condition_abnormal_mask(
        rgb,
        condition
    )

    affected_mask = (
        leaf_mask &
        abnormal_mask
    )

    leaf_pixels = int(
        np.count_nonzero(
            leaf_mask
        )
    )

    affected_pixels = int(
        np.count_nonzero(
            affected_mask
        )
    )

    if leaf_pixels == 0:

        percentage = 0.0

    else:

        percentage = (
            affected_pixels
            / leaf_pixels
        ) * 100.0

    percentage = float(
        np.clip(
            percentage,
            0.0,
            100.0
        )
    )

    severity = _severity_label(
        percentage
    )

    return {
        "affected_percentage": round(
            percentage,
            2
        ),

        "severity": severity,

        "severity_action": _severity_action(
            severity
        ),

        "severity_method": (
            "Condition-aware visual pixel analysis"
        ),

        "severity_note": (
            "This percentage is a visual estimate based on image colour "
            "and symptom coverage. The Mild/Moderate/Severe thresholds "
            "are project-defined and should be validated with expert-labelled "
            "severity data before clinical or agricultural decision use."
        )
    }