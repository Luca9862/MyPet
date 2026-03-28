import 'package:flutter/material.dart';

import '../medical/vaccines_screen.dart';
import '../medical/visits_screen.dart';
import '../notes/notes_screen.dart';
import '../steps/step_counter_screen.dart';

class PetInfoScreen extends StatelessWidget {
  const PetInfoScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Scaffold(
      appBar: AppBar(
        title: const Text('Health & Info'),
      ),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          _MenuCard(
            icon: Icons.vaccines,
            title: 'Vaccinations',
            subtitle: 'Track your pet\'s vaccines and recall dates',
            color: theme.colorScheme.primaryContainer,
            onTap: () => Navigator.push(
              context,
              MaterialPageRoute(builder: (_) => const VaccinesScreen()),
            ),
          ),
          const SizedBox(height: 12),
          _MenuCard(
            icon: Icons.local_hospital,
            title: 'Vet Visits',
            subtitle: 'Record veterinary appointments',
            color: theme.colorScheme.secondaryContainer,
            onTap: () => Navigator.push(
              context,
              MaterialPageRoute(builder: (_) => const VisitsScreen()),
            ),
          ),
          const SizedBox(height: 12),
          _MenuCard(
            icon: Icons.note_alt,
            title: 'Notes & Medicines',
            subtitle: 'Keep notes about your pet\'s health',
            color: theme.colorScheme.tertiaryContainer,
            onTap: () => Navigator.push(
              context,
              MaterialPageRoute(builder: (_) => const NotesScreen()),
            ),
          ),
          const SizedBox(height: 12),
          _MenuCard(
            icon: Icons.directions_walk,
            title: 'Activity Tracker',
            subtitle: 'Track steps and calories',
            color: theme.colorScheme.surfaceContainerHighest,
            onTap: () => Navigator.push(
              context,
              MaterialPageRoute(builder: (_) => const StepCounterScreen()),
            ),
          ),
        ],
      ),
    );
  }
}

class _MenuCard extends StatelessWidget {
  final IconData icon;
  final String title;
  final String subtitle;
  final Color color;
  final VoidCallback onTap;

  const _MenuCard({
    required this.icon,
    required this.title,
    required this.subtitle,
    required this.color,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return Card(
      color: color,
      clipBehavior: Clip.antiAlias,
      child: ListTile(
        leading: Icon(icon, size: 32),
        title: Text(title, style: const TextStyle(fontWeight: FontWeight.w600)),
        subtitle: Text(subtitle),
        trailing: const Icon(Icons.chevron_right),
        onTap: onTap,
        contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
      ),
    );
  }
}
