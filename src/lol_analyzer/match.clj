(ns lol-analyzer.match)

(defn extract-player-stats [match puuid]
  (let [participants (get-in match [:info :participants])]
    (some #(when (= (:puuid %) puuid) %) participants)))

(defn extract-lane-opponent [match puuid]
  (let [player (extract-player-stats match puuid)
        participants (get-in match [:info :participants])]
    (some #(when (and (= (:teamPosition %) (:teamPosition player))
                      (not= (:teamId %) (:teamId player)))
             %)
          participants)))

(defn extract-player-runes [match puuid]
  (let [perks (:perks (extract-player-stats match puuid))
        [primary secondary] (:styles perks)]
    {:primary-tree (:style primary)
     :secondary-tree (:style secondary)
     :primary-runes (:selections primary)
     :secondary-runes (:selections secondary)
     :stat-perks (:statPerks perks)}))