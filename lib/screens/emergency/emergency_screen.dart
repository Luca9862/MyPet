import 'package:flutter/material.dart';
import 'package:url_launcher/url_launcher.dart';

class EmergencyScreen extends StatelessWidget {
  const EmergencyScreen({super.key});

  Future<void> _makeCall(String number) async {
    final uri = Uri.parse('tel:$number');
    if (await canLaunchUrl(uri)) {
      await launchUrl(uri);
    }
  }

  Future<void> _openUrl(String url) async {
    final uri = Uri.parse(url);
    if (await canLaunchUrl(uri)) {
      await launchUrl(uri, mode: LaunchMode.externalApplication);
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Scaffold(
      appBar: AppBar(title: const Text('Emergency')),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          Text(
            'Emergency Contacts',
            style: theme.textTheme.headlineSmall?.copyWith(fontWeight: FontWeight.bold),
          ),
          const SizedBox(height: 16),
          _EmergencyCard(
            icon: Icons.emergency,
            title: 'Emergency Number',
            subtitle: '112',
            color: theme.colorScheme.errorContainer,
            onTap: () => _showCallConfirmation(context, '112'),
          ),
          const SizedBox(height: 12),
          _EmergencyCard(
            icon: Icons.pets,
            title: 'ENPA - Animal Welfare',
            subtitle: '02 97064220',
            color: theme.colorScheme.primaryContainer,
            onTap: () => _showCallConfirmation(context, '0297064220'),
          ),
          const SizedBox(height: 12),
          _EmergencyCard(
            icon: Icons.language,
            title: 'Ministry of Health',
            subtitle: 'www.salute.gov.it',
            color: theme.colorScheme.secondaryContainer,
            onTap: () => _openUrl('https://www.salute.gov.it'),
          ),
        ],
      ),
    );
  }

  void _showCallConfirmation(BuildContext context, String number) {
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Confirm Call'),
        content: Text('Call $number?'),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
          FilledButton(
            onPressed: () {
              Navigator.pop(ctx);
              _makeCall(number);
            },
            child: const Text('Call'),
          ),
        ],
      ),
    );
  }
}

class _EmergencyCard extends StatelessWidget {
  final IconData icon;
  final String title;
  final String subtitle;
  final Color color;
  final VoidCallback onTap;

  const _EmergencyCard({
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
