(ns com.github.damn.color)

(defn- color-to-int-bits
  [[r g b a]]
  (assert (every? #(<= 0.0 (double %) 1.0) [r g b a]) [r g b a])
  (unchecked-int
    (bit-or (bit-shift-left (unchecked-int (* 255.0 (float a))) 24)
            (bit-shift-left (unchecked-int (* 255.0 (float b))) 16)
            (bit-shift-left (unchecked-int (* 255.0 (float g))) 8)
            (unchecked-int (* 255.0 (float r))))))

(defn- mask-abgr-bits
  "Clear bit 24 of an ABGR8888 int so the bits are never a float NaN/Inf
  pattern. Needed only because this spritebatch stores color in a float-array
  slot via `Float/intBitsToFloat`.

  `0xfeffffff` = all bits 1 except bit 24 (one bit of the float exponent)."
  [abgr8888]
  (unchecked-int (bit-and (unchecked-int abgr8888)
                          (unchecked-int 0xfeffffff))))

(defn float-bits
  "RGBA vector → spritebatch color float (`color-to-int-bits`, mask, reinterpret)."
  [rgba]
  (-> rgba
      color-to-int-bits
      mask-abgr-bits
      Float/intBitsToFloat))
