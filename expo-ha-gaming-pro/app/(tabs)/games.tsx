import React, { useEffect, useState } from 'react';
import {
  ActivityIndicator,
  FlatList,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { ScreenHeader } from '../../src/components/ScreenHeader';
import { useAppTheme } from '../../src/theme/ThemeContext';
import { supabase } from '../../src/lib/supabase';
import { Game, PLATFORM_CATEGORIES } from '../../src/types/database';

export default function GamesScreen() {
  const { colors } = useAppTheme();
  const [selectedPlatform, setSelectedPlatform] = useState<string>('Tous');
  const [games, setGames] = useState<Game[]>([]);
  const [loading, setLoading] = useState<boolean>(false);

  useEffect(() => {
    let active = true;
    async function loadGames() {
      if (!supabase) return;
      setLoading(true);
      try {
        const { data } = await supabase
          .from('games')
          .select('*')
          .eq('is_published', true)
          .order('created_at', { ascending: false })
          .limit(40);
        if (active && data) {
          setGames(data as Game[]);
        }
      } finally {
        if (active) setLoading(false);
      }
    }
    loadGames();
    return () => {
      active = false;
    };
  }, []);

  const platforms = ['Tous', ...PLATFORM_CATEGORIES];

  return (
    <View style={[styles.root, { backgroundColor: colors.background }]}>
      <ScreenHeader title="Jeux" subtitle="Bibliothèque Multi-Plateformes" />

      <View style={styles.filterBar}>
        <ScrollView
          horizontal
          showsHorizontalScrollIndicator={false}
          contentContainerStyle={styles.filterContent}
        >
          {platforms.map((item) => {
            const active = selectedPlatform === item;
            return (
              <Pressable
                key={item}
                onPress={() => setSelectedPlatform(item)}
                style={[
                  styles.filterChip,
                  {
                    backgroundColor: active ? colors.primary : colors.surface,
                    borderColor: active ? colors.primaryAccent : colors.cardBorder,
                  },
                ]}
              >
                <Text
                  style={[
                    styles.filterText,
                    { color: active ? colors.onPrimary : colors.textSecondary },
                  ]}
                >
                  {item}
                </Text>
              </Pressable>
            );
          })}
        </ScrollView>
      </View>

      {loading ? (
        <View style={styles.centerState}>
          <ActivityIndicator size="large" color={colors.primaryAccent} />
        </View>
      ) : (
        <FlatList
          data={games}
          keyExtractor={(item) => item.id}
          numColumns={2}
          columnWrapperStyle={styles.columnWrapper}
          contentContainerStyle={styles.gridContent}
          ListEmptyComponent={
            <View
              style={[
                styles.emptyCard,
                { backgroundColor: colors.surface, borderColor: colors.cardBorder },
              ]}
            >
              <Ionicons name="albums-outline" size={34} color={colors.primaryAccent} />
              <Text style={[styles.emptyTitle, { color: colors.textPrimary }]}>
                Catalogue prêt pour Supabase
              </Text>
              <Text style={[styles.emptyDesc, { color: colors.textSecondary }]}>
                Exécutez schema.sql dans Supabase puis ajoutez vos jeux depuis l&apos;espace
                administrateur pour les afficher ici en grille à 2 colonnes.
              </Text>
            </View>
          }
          renderItem={({ item }) => (
            <View
              style={[
                styles.gameCard,
                { backgroundColor: colors.surface, borderColor: colors.cardBorder },
              ]}
            >
              <Text numberOfLines={2} style={[styles.gameTitle, { color: colors.textPrimary }]}>
                {item.title}
              </Text>
              <Text style={[styles.gameMeta, { color: colors.textSecondary }]}>
                {item.file_size} · v{item.version}
              </Text>
              <View style={[styles.modePill, { backgroundColor: colors.badgeBg }]}>
                <Text style={[styles.modeText, { color: colors.primaryAccent }]}>
                  {item.mode.toUpperCase()}
                </Text>
              </View>
            </View>
          )}
        />
      )}
    </View>
  );
}

const styles = StyleSheet.create({
  root: { flex: 1 },
  filterBar: { paddingVertical: 12 },
  filterContent: { paddingHorizontal: 16, gap: 8 },
  filterChip: {
    paddingHorizontal: 14,
    paddingVertical: 8,
    borderRadius: 999,
    borderWidth: 1,
  },
  filterText: { fontSize: 13, fontWeight: '700' },
  centerState: { flex: 1, alignItems: 'center', justifyContent: 'center' },
  gridContent: { paddingHorizontal: 16, paddingBottom: 28, gap: 12 },
  columnWrapper: { gap: 12 },
  gameCard: {
    flex: 1,
    borderRadius: 14,
    borderWidth: 1,
    padding: 12,
    gap: 6,
  },
  gameTitle: { fontSize: 14, fontWeight: '800' },
  gameMeta: { fontSize: 12 },
  modePill: {
    alignSelf: 'flex-start',
    paddingHorizontal: 8,
    paddingVertical: 3,
    borderRadius: 6,
    marginTop: 4,
  },
  modeText: { fontSize: 10.5, fontWeight: '800' },
  emptyCard: {
    borderRadius: 16,
    borderWidth: 1,
    padding: 24,
    alignItems: 'center',
    gap: 10,
    marginTop: 12,
  },
  emptyTitle: { fontSize: 16, fontWeight: '800', textAlign: 'center' },
  emptyDesc: { fontSize: 13.5, textAlign: 'center', lineHeight: 20 },
});
