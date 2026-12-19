import React, { useEffect, useState } from 'react';
import { ScrollView, StyleSheet, Text, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { ScreenHeader } from '../../src/components/ScreenHeader';
import { useAppTheme } from '../../src/theme/ThemeContext';
import { supabase } from '../../src/lib/supabase';
import { NewsArticle } from '../../src/types/database';

export default function NewsScreen() {
  const { colors } = useAppTheme();
  const [articles, setArticles] = useState<NewsArticle[]>([]);

  useEffect(() => {
    let active = true;
    async function loadNews() {
      if (!supabase) return;
      const { data } = await supabase
        .from('news_articles')
        .select('*')
        .eq('is_published', true)
        .order('published_at', { ascending: false })
        .limit(20);
      if (active && data) {
        setArticles(data as NewsArticle[]);
      }
    }
    loadNews();
    return () => {
      active = false;
    };
  }, []);

  return (
    <View style={[styles.root, { backgroundColor: colors.background }]}>
      <ScreenHeader title="Actualités" subtitle="Annonces & Mises à jour" />

      <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
        {articles.length === 0 ? (
          <View
            style={[
              styles.emptyCard,
              { backgroundColor: colors.surface, borderColor: colors.cardBorder },
            ]}
          >
            <Ionicons name="newspaper-outline" size={34} color={colors.primaryAccent} />
            <Text style={[styles.emptyTitle, { color: colors.textPrimary }]}>
              Fil d&apos;actualités H.A Gaming Pro
            </Text>
            <Text style={[styles.emptyDesc, { color: colors.textSecondary }]}>
              Les nouveaux jeux, mises à jour d&apos;émulateurs, tutoriels et annonces officielles
              publiés dans news_articles apparaîtront ici en temps réel.
            </Text>
          </View>
        ) : (
          articles.map((article) => (
            <View
              key={article.id}
              style={[
                styles.articleCard,
                { backgroundColor: colors.surface, borderColor: colors.cardBorder },
              ]}
            >
              <View style={[styles.tagPill, { backgroundColor: colors.badgeBg }]}>
                <Text style={[styles.tagText, { color: colors.primaryAccent }]}>
                  {article.tag.toUpperCase()}
                </Text>
              </View>
              <Text style={[styles.articleTitle, { color: colors.textPrimary }]}>
                {article.title}
              </Text>
              <Text style={[styles.articleSummary, { color: colors.textSecondary }]}>
                {article.summary}
              </Text>
            </View>
          ))
        )}
      </ScrollView>
    </View>
  );
}

const styles = StyleSheet.create({
  root: { flex: 1 },
  content: { padding: 16, gap: 12, paddingBottom: 32 },
  emptyCard: {
    borderRadius: 16,
    borderWidth: 1,
    padding: 24,
    alignItems: 'center',
    gap: 10,
  },
  emptyTitle: { fontSize: 16, fontWeight: '800', textAlign: 'center' },
  emptyDesc: { fontSize: 13.5, textAlign: 'center', lineHeight: 20 },
  articleCard: {
    borderRadius: 14,
    borderWidth: 1,
    padding: 16,
    gap: 8,
  },
  tagPill: {
    alignSelf: 'flex-start',
    paddingHorizontal: 8,
    paddingVertical: 4,
    borderRadius: 6,
  },
  tagText: { fontSize: 10.5, fontWeight: '800' },
  articleTitle: { fontSize: 16, fontWeight: '800' },
  articleSummary: { fontSize: 13.5, lineHeight: 20 },
});
