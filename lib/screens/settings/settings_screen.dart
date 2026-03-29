import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../providers/pet_provider.dart';
import '../../providers/step_provider.dart';
import '../../providers/vaccine_provider.dart';
import '../../providers/visit_provider.dart';
import '../../providers/note_provider.dart';

class SettingsScreen extends StatelessWidget {
  const SettingsScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Scaffold(
      appBar: AppBar(
        title: const Text('Settings'),
        centerTitle: true,
      ),
      body: ListView(
        children: [
          const SizedBox(height: 8),
          _SectionHeader('Data Management', theme),
          ListTile(
            leading: const Icon(Icons.restart_alt),
            title: const Text('Reset Step Counter'),
            subtitle: const Text('Clear all step data'),
            onTap: () => _confirmAction(
              context,
              'Reset Steps',
              'This will reset your step counter to zero.',
              () {
                context.read<StepProvider>().resetSteps();
                ScaffoldMessenger.of(context).showSnackBar(
                  const SnackBar(content: Text('Step counter reset')),
                );
              },
            ),
          ),
          ListTile(
            leading: const Icon(Icons.delete_outline),
            title: const Text('Delete Pet'),
            subtitle: const Text('Remove your pet and all associated data'),
            onTap: () => _confirmAction(
              context,
              'Delete Pet',
              'This will permanently delete your pet and all data (vaccines, visits, notes). This action cannot be undone.',
              () {
                final petProv = context.read<PetProvider>();
                final vaccineProv = context.read<VaccineProvider>();
                final visitProv = context.read<VisitProvider>();
                final noteProv = context.read<NoteProvider>();
                final stepProv = context.read<StepProvider>();

                () async {
                  await petProv.deletePet();
                  for (final v in List.of(vaccineProv.vaccines)) {
                    await vaccineProv.deleteVaccine(v);
                  }
                  for (final v in List.of(visitProv.visits)) {
                    await visitProv.deleteVisit(v);
                  }
                  for (final n in List.of(noteProv.notes)) {
                    await noteProv.deleteNote(n);
                  }
                  stepProv.resetSteps();
                }();
                ScaffoldMessenger.of(context).showSnackBar(
                  const SnackBar(content: Text('All data deleted')),
                );
              },
            ),
          ),
          const Divider(),
          _SectionHeader('About', theme),
          ListTile(
            leading: const Icon(Icons.info_outline),
            title: const Text('App Info'),
            subtitle: const Text('MyPet v1.0.0'),
            onTap: () => showAboutDialog(
              context: context,
              applicationName: 'MyPet',
              applicationVersion: '1.0.0',
              applicationLegalese: 'A simple app to manage your pet\'s life.',
            ),
          ),
        ],
      ),
    );
  }

  void _confirmAction(
    BuildContext context,
    String title,
    String message,
    VoidCallback onConfirm,
  ) {
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Text(title),
        content: Text(message),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
          FilledButton(
            onPressed: () {
              Navigator.pop(ctx);
              onConfirm();
            },
            style: FilledButton.styleFrom(
              backgroundColor: Theme.of(context).colorScheme.error,
            ),
            child: const Text('Confirm'),
          ),
        ],
      ),
    );
  }
}

class _SectionHeader extends StatelessWidget {
  final String title;
  final ThemeData theme;

  const _SectionHeader(this.title, this.theme);

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(16, 8, 16, 4),
      child: Text(
        title,
        style: theme.textTheme.titleSmall?.copyWith(
          color: theme.colorScheme.primary,
          fontWeight: FontWeight.w600,
        ),
      ),
    );
  }
}
