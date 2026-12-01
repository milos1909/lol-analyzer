(ns lol-analyzer.analysis
  (:require [lol-analyzer.match :as match]))

(defn calculate-champion-win-rate [matches champion-id]
  (let [champion-matches (filter #(= (:championId %) champion-id) matches)
        total-games (count champion-matches)
        wins (count (filter :win champion-matches))]
    (* 100.0 (/ wins total-games))))

(defn group-matchups [matches puuid champion-id]
  (let [matchups (keep (fn [match]
                         (let [player (match/extract-player-stats match puuid)
                               opponent (match/extract-lane-opponent match puuid)]
                           (when (= (:championId player) champion-id)
                             {:position (:teamPosition player)
                              :opponent (:championName opponent)
                              :match match})))
                       matches)]
    (into {}
          (map (fn [[position matches]]
                 [position
                  (into {}
                        (map (fn [[opponent matchups]]
                               [opponent (mapv :match matchups)]))
                        (group-by :opponent matches))]))
          (group-by :position matchups))))

(defn calculate-matchup-stats [matches puuid]
  (let [player-stats (map #(match/extract-player-stats % puuid) matches)
        games (count matches)
        wins (count (filter :win player-stats))
        losses (count (remove :win player-stats))
        win-rate (if (pos? games)
                   (* (/ wins games) 100.0)
                   0.0)]
    {:games games
     :wins wins
     :losses losses
     :win-rate win-rate}))

(defn calculate-all-matchup-stats [grouped-matches puuid]
  (into {}
        (map (fn [[position matchups]]
               [position
                (into {}
                      (map (fn [[opponent matches]]
                             [opponent (calculate-matchup-stats matches puuid)]))
                      matchups)]))
        grouped-matches))

(defn get-all-matchup-stats [matches puuid champion-id]
  (-> matches
      (group-matchups puuid champion-id)
      (calculate-all-matchup-stats puuid)))


(defn get-matchup [matches puuid champion opponent-champion]
  (filter
    (fn [match-data]
      (let [player (match/extract-player-stats match-data puuid)
            opponent (match/extract-lane-opponent match-data puuid)]
        (and player
             opponent
             (= (:championName player) champion)
             (= (:championName opponent) opponent-champion))))
    matches))
