import React, { useEffect, useState } from 'react';
import { AppState, Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { TrackOlapLocation as sdk } from 'trackolap-location-react-native';

type Action = 'init' | 'startTracking' | 'endTracking' | 'logout' | 'refresh' | 'requestPermissions' | 'simulatePunch';

export default function App() {
  const [mode, setMode] = useState('');
  const [status, setStatus] = useState('IDLE');
  const [attendance, setAttendance] = useState('UNKNOWN');
  const [message, setMessage] = useState('');
  const [busy, setBusy] = useState(false);
  const preview = mode === 'PREVIEW';
  const active = !['IDLE', 'STOPPED', 'REVOCATION_PENDING'].includes(status);

  useEffect(() => {
    let visible = true;
    const read = async () => {
      if (AppState.currentState === 'background') return;
      try {
        const [value, punch] = await Promise.all([sdk.status(), sdk.punchState()]);
        if (visible) { setStatus(value); setAttendance(punch); }
      } catch { if (visible) setMessage('Status unavailable'); }
    };
    sdk.mode().then(value => { if (visible) setMode(value); })
      .catch(() => setMessage('Android plugin unavailable'));
    void read();
    const timer = setInterval(read, 1500);
    return () => { visible = false; clearInterval(timer); };
  }, []);

  async function run(action: Action) {
    if (busy) return;
    setBusy(true);
    setMessage('');
    try {
      const result = await sdk[action]();
      if (action === 'requestPermissions') setMessage(result);
      else { setStatus(result); setAttendance(await sdk.punchState()); }
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Action unavailable');
    } finally { setBusy(false); }
  }

  function button(action: Action, label: string, secondary = false) {
    return (
      <Pressable accessibilityRole="button" disabled={busy} onPress={() => run(action)}
        style={({ pressed }) => [styles.button, secondary && styles.secondary,
          (pressed || busy) && styles.dim]}>
        <Text style={[styles.label, secondary && styles.link, action === 'logout' && styles.end]}>
          {label}
        </Text>
      </Pressable>
    );
  }

  return (
    <ScrollView style={styles.screen} contentContainerStyle={styles.page}>
      <Text style={styles.brand}>TrackOlap · React Native</Text>
      <Text style={styles.mode}>{mode}</Text>
      <Text style={styles.title}>Location SDK</Text>
      <Text style={styles.body}>{preview
        ? 'Simulate a shift on this device. No location is collected or sent.'
        : 'Use a test account. An enabled heartbeat can start sharing real locations and device alerts, even while minimized.'}</Text>
      <View style={styles.card}>
        <Text style={styles.link}>Session status</Text>
        <Text accessibilityLiveRegion="polite" style={styles.status}>{status}</Text>
        {active && <Text style={styles.link}>Attendance · {attendance}</Text>}
      </View>
      {!!mode && <>
        {!active ? button('init', 'Initialize SDK') : <>
          {preview && button('simulatePunch', attendance === 'IN' ? 'Simulate punch-out' : 'Simulate punch-in')}
          {button('startTracking', 'Start tracking', preview)}
          {button('endTracking', 'End tracking', true)}
          {button('refresh', 'Refresh heartbeat', true)}
        </>}
        {!preview && button('requestPermissions', 'Review permissions', true)}
        {active && button('logout', 'Sign out', true)}
      </>}
      <Text accessibilityLiveRegion="polite" style={styles.body}>{message}</Text>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  screen: { backgroundColor: '#f5f8f7' },
  page: { paddingHorizontal: 24, paddingVertical: 60, maxWidth: 520, width: '100%', alignSelf: 'center' },
  brand: { color: '#142e2c', fontSize: 18, fontWeight: '700', marginBottom: 48 },
  mode: { color: '#00685c', fontSize: 13, fontWeight: '700', letterSpacing: 1.5 },
  title: { color: '#142e2c', fontSize: 34, fontWeight: '700', marginTop: 6 },
  body: { color: '#3b5451', fontSize: 17, lineHeight: 25, marginTop: 12 },
  card: { backgroundColor: '#def3ed', padding: 22, borderRadius: 20, marginVertical: 24 },
  status: { color: '#004d44', fontSize: 22, fontWeight: '700', marginTop: 6 },
  button: { backgroundColor: '#00685c', borderRadius: 14, padding: 18 },
  secondary: { backgroundColor: 'transparent' },
  label: { color: '#fff', fontWeight: '600', fontSize: 16, textAlign: 'center' },
  link: { color: '#00685c' },
  end: { color: '#98372d' },
  dim: { opacity: 0.55 },
});
