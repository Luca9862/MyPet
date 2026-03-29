import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:provider/provider.dart';

import '../../providers/vaccine_provider.dart';

class VaccinesScreen extends StatelessWidget {
  const VaccinesScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final provider = context.watch<VaccineProvider>();
    final vaccines = provider.vaccines;
    final theme = Theme.of(context);

    return Scaffold(
      appBar: AppBar(title: const Text('Vaccinations')),
      body: vaccines.isEmpty
          ? Center(
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Icon(Icons.vaccines, size: 80, color: theme.colorScheme.outline),
                  const SizedBox(height: 16),
                  Text('No vaccines recorded', style: theme.textTheme.titleMedium),
                ],
              ),
            )
          : ListView.builder(
              padding: const EdgeInsets.all(16),
              itemCount: vaccines.length,
              itemBuilder: (context, index) {
                final vaccine = vaccines[index];
                return Card(
                  child: ListTile(
                    leading: const CircleAvatar(child: Icon(Icons.vaccines)),
                    title: Text(vaccine.name, style: const TextStyle(fontWeight: FontWeight.w600)),
                    subtitle: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text('Date: ${vaccine.date}'),
                        if (vaccine.recallDate.isNotEmpty)
                          Text('Recall: ${vaccine.recallDate}'),
                      ],
                    ),
                    trailing: Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        IconButton(
                          icon: const Icon(Icons.edit_outlined),
                          onPressed: () => _showAddDialog(context, provider, existing: vaccine),
                        ),
                        IconButton(
                          icon: const Icon(Icons.delete_outline),
                          onPressed: () => _confirmDelete(context, provider, vaccine),
                        ),
                      ],
                    ),
                    isThreeLine: vaccine.recallDate.isNotEmpty,
                  ),
                );
              },
            ),
      floatingActionButton: FloatingActionButton(
        onPressed: () => _showAddDialog(context, provider),
        child: const Icon(Icons.add),
      ),
    );
  }

  void _showAddDialog(BuildContext context, VaccineProvider provider, {dynamic existing}) {
    final isEditing = existing != null;
    final nameController = TextEditingController(text: isEditing ? existing.name : '');
    final dateController = TextEditingController(text: isEditing ? existing.date : '');
    final recallController = TextEditingController(text: isEditing ? existing.recallDate : '');

    Future<void> pickDate(TextEditingController controller) async {
      final date = await showDatePicker(
        context: context,
        initialDate: DateTime.now(),
        firstDate: DateTime(2000),
        lastDate: DateTime(2100),
      );
      if (date != null) {
        controller.text = DateFormat('dd/MM/yyyy').format(date);
      }
    }

    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Text(isEditing ? 'Edit Vaccine' : 'Add Vaccine'),
        content: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextField(
                controller: nameController,
                decoration: const InputDecoration(
                  labelText: 'Vaccine Name *',
                  border: OutlineInputBorder(),
                ),
              ),
              const SizedBox(height: 12),
              TextField(
                controller: dateController,
                decoration: const InputDecoration(
                  labelText: 'Date *',
                  border: OutlineInputBorder(),
                  suffixIcon: Icon(Icons.calendar_today),
                ),
                readOnly: true,
                onTap: () => pickDate(dateController),
              ),
              const SizedBox(height: 12),
              TextField(
                controller: recallController,
                decoration: const InputDecoration(
                  labelText: 'Recall Date',
                  border: OutlineInputBorder(),
                  suffixIcon: Icon(Icons.calendar_today),
                ),
                readOnly: true,
                onTap: () => pickDate(recallController),
              ),
            ],
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(ctx),
            child: const Text('Cancel'),
          ),
          FilledButton(
            onPressed: () {
              if (nameController.text.trim().isEmpty || dateController.text.trim().isEmpty) return;
              if (isEditing) {
                existing.name = nameController.text.trim();
                existing.date = dateController.text.trim();
                existing.recallDate = recallController.text.trim();
                provider.updateVaccine(existing);
              } else {
                provider.addVaccine(
                  name: nameController.text.trim(),
                  date: dateController.text.trim(),
                  recallDate: recallController.text.trim(),
                );
              }
              Navigator.pop(ctx);
              ScaffoldMessenger.of(context).showSnackBar(
                SnackBar(content: Text(isEditing ? 'Vaccine updated' : 'Vaccine added')),
              );
            },
            child: Text(isEditing ? 'Save' : 'Add'),
          ),
        ],
      ),
    );
  }

  void _confirmDelete(BuildContext context, VaccineProvider provider, vaccine) {
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Delete Vaccine'),
        content: Text('Delete "${vaccine.name}"?'),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
          FilledButton(
            onPressed: () {
              provider.deleteVaccine(vaccine);
              Navigator.pop(ctx);
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(content: Text('Vaccine deleted')),
              );
            },
            child: const Text('Delete'),
          ),
        ],
      ),
    );
  }
}
